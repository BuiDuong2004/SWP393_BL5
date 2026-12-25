-- BP06 | MySQL 8.0.46 | MySQL Workbench hoặc mysql CLI
-- Chạy cả khối trong một phiên riêng. Dừng ngay nếu gặp lỗi.
USE dementia_care;
SELECT DATABASE() AS target_db, VERSION() AS server_version, @@foreign_key_checks AS fk_checks;

DELIMITER $$
CREATE PROCEDURE dementia_care.bp06_install_v1_8a71()
SQL SECURITY INVOKER
BEGIN
    IF @@SESSION.foreign_key_checks <> 1 OR @@SESSION.check_constraint_checks <> 1 THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'BP06: enable FK and CHECK enforcement first';
    END IF;

    IF (SELECT COUNT(*) FROM information_schema.tables
        WHERE table_schema = 'dementia_care' AND engine = 'InnoDB'
          AND table_name IN ('users','staff','patient','room','activity','activity_participation')) <> 6
    OR (SELECT COUNT(*) FROM information_schema.columns
        WHERE table_schema = 'dementia_care' AND data_type = 'int'
          AND column_type NOT LIKE '%unsigned%' AND column_key = 'PRI'
          AND ((table_name = 'users' AND column_name = 'user_id')
            OR (table_name IN ('staff','patient','room','activity','activity_participation') AND column_name = 'id'))) <> 6
    OR (SELECT COUNT(*) FROM information_schema.columns
        WHERE table_schema = 'dementia_care' AND table_name = 'activity_participation'
          AND column_name = 'activity_id' AND data_type = 'int' AND column_type NOT LIKE '%unsigned%') <> 1
    OR NOT EXISTS (SELECT 1 FROM information_schema.columns WHERE table_schema = 'dementia_care'
                   AND table_name = 'activity' AND column_name = 'start_time') THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'BP06: unexpected base schema or key types';
    END IF;

    IF EXISTS (SELECT 1 FROM information_schema.tables
               WHERE table_schema = 'dementia_care' AND table_name IN ('activity_month_plan', 'activity_budget_line', 'activity_invoice', 'activity_media', 'activity_plan_review', 'activity_review_event'))
    OR EXISTS (SELECT 1 FROM information_schema.columns
               WHERE table_schema = 'dementia_care' AND (
            (table_name = 'activity' AND column_name IN ('month_plan_id', 'objective', 'materials', 'procedure_steps', 'safety_notes', 'target_level', 'evaluation', 'evaluated_at')) OR
            (table_name = 'activity_participation' AND column_name IN ('caregiver_note', 'memory_observation', 'doctor_note', 'reviewed_by', 'reviewed_at', 'recorded_at', 'doctor_guidance', 'guidance_by', 'guidance_at'))))
    OR EXISTS (SELECT 1 FROM information_schema.table_constraints
               WHERE constraint_schema = 'dementia_care' AND LEFT(constraint_name,8) = 'fk_bp06_')
    OR EXISTS (SELECT 1 FROM information_schema.statistics
               WHERE table_schema = 'dementia_care' AND table_name IN ('activity','activity_participation')
                 AND index_name IN ('uq_bp06_act','uq_bp06_part','ix_bp06_month_time')) THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'BP06: existing or partial installation; inspect before continuing';
    END IF;

    CREATE TABLE activity_month_plan (
        id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
        plan_month date NOT NULL UNIQUE CHECK (DAYOFMONTH(plan_month) = 1),
        title VARCHAR(200) NOT NULL,
        objectives TEXT NOT NULL,
        budget_limit DECIMAL(16,0) NOT NULL CHECK (budget_limit>0),
        manager_id INT NOT NULL,
        created_by_staff_id INT NOT NULL,
        coordinator_id INT NOT NULL,
        status VARCHAR(20) NOT NULL DEFAULT 'DRAFT' CHECK(status IN ('DRAFT','SUBMITTED','APPROVED','REJECTED','CLOSED')),
        created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
        closed_at DATETIME,
        CONSTRAINT fk_bp06_month_plan_1 FOREIGN KEY (manager_id) REFERENCES staff(id),
        CONSTRAINT fk_bp06_month_plan_2 FOREIGN KEY (created_by_staff_id) REFERENCES staff(id),
        CONSTRAINT fk_bp06_month_plan_3 FOREIGN KEY (coordinator_id) REFERENCES staff(id)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

    ALTER TABLE activity
        ADD COLUMN month_plan_id INT NULL,
        ADD COLUMN objective TEXT NULL,
        ADD COLUMN materials TEXT NULL,
        ADD COLUMN procedure_steps TEXT NULL,
        ADD COLUMN safety_notes TEXT NULL,
        ADD COLUMN target_level VARCHAR(20) NULL CHECK(target_level IN ('ALL','MILD','MODERATE','SEVERE')),
        ADD COLUMN evaluation TEXT NULL,
        ADD COLUMN evaluated_at DATETIME NULL,
        ADD UNIQUE KEY uq_bp06_act (id, month_plan_id),
        ADD INDEX ix_bp06_month_time (month_plan_id, start_time),
        ADD CONSTRAINT fk_bp06_month_plan_id FOREIGN KEY (month_plan_id) REFERENCES activity_month_plan(id);

    ALTER TABLE activity_participation
        ADD COLUMN caregiver_note TEXT NULL,
        ADD COLUMN memory_observation VARCHAR(20) NULL CHECK(memory_observation IN ('NOT_ASSESSED','UNCHANGED','CONCERN','POSITIVE')),
        ADD COLUMN doctor_note TEXT NULL,
        ADD COLUMN reviewed_by INT NULL,
        ADD COLUMN reviewed_at DATETIME NULL,
        ADD COLUMN recorded_at DATETIME NULL,
        ADD COLUMN doctor_guidance TEXT NULL,
        ADD COLUMN guidance_by INT NULL,
        ADD COLUMN guidance_at DATETIME NULL,
        ADD UNIQUE KEY uq_bp06_part (id, activity_id),
        ADD CONSTRAINT fk_bp06_reviewed_by FOREIGN KEY (reviewed_by) REFERENCES staff(id),
        ADD CONSTRAINT fk_bp06_guidance_by FOREIGN KEY (guidance_by) REFERENCES staff(id);

    CREATE TABLE activity_budget_line (
        id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
        plan_id INT NOT NULL,
        activity_id INT NOT NULL,
        category VARCHAR(50) NOT NULL CHECK(category IN ('MATERIAL','FOOD','SERVICE','TRANSPORT','OTHER')),
        item_name VARCHAR(200) NOT NULL,
        quantity INT NOT NULL CHECK(quantity BETWEEN 1 AND 100000),
        unit_price DECIMAL(14,0) NOT NULL CHECK(unit_price>0),
        no_expense_note TEXT,
        settled_by INT,
        settled_at DATETIME,
        UNIQUE(id,plan_id),
        CONSTRAINT fk_bp06_budget_line_1 FOREIGN KEY (plan_id) REFERENCES activity_month_plan(id),
        CONSTRAINT fk_bp06_budget_line_2 FOREIGN KEY (activity_id) REFERENCES activity(id),
        CONSTRAINT fk_bp06_budget_line_3 FOREIGN KEY (settled_by) REFERENCES users(user_id),
        CONSTRAINT fk_bp06_budget_line_4 FOREIGN KEY (activity_id,plan_id) REFERENCES activity(id,month_plan_id)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

    CREATE TABLE activity_invoice (
        id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
        plan_id INT NOT NULL,
        budget_line_id INT NOT NULL,
        vendor VARCHAR(200) NOT NULL,
        invoice_no VARCHAR(100) NOT NULL,
        invoice_date date NOT NULL,
        amount DECIMAL(16,0) NOT NULL CHECK(amount>0),
        content_type VARCHAR(30) NOT NULL CHECK(content_type IN ('application/pdf','image/jpeg')),
        file_data MEDIUMBLOB NOT NULL CHECK(OCTET_LENGTH(file_data) BETWEEN 1 AND 5242880),
        submitted_by INT NOT NULL,
        status VARCHAR(20) NOT NULL DEFAULT 'PENDING' CHECK(status IN ('PENDING','APPROVED','REJECTED')),
        review_note TEXT,
        reviewed_by INT,
        reviewed_at DATETIME,
        UNIQUE(vendor,invoice_no),
        CONSTRAINT fk_bp06_invoice_1 FOREIGN KEY (plan_id) REFERENCES activity_month_plan(id),
        CONSTRAINT fk_bp06_invoice_2 FOREIGN KEY (submitted_by) REFERENCES staff(id),
        CONSTRAINT fk_bp06_invoice_3 FOREIGN KEY (reviewed_by) REFERENCES users(user_id),
        CONSTRAINT fk_bp06_invoice_4 FOREIGN KEY (budget_line_id,plan_id) REFERENCES activity_budget_line(id,plan_id),
        INDEX ix_bp06_invoice (plan_id, status)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

    CREATE TABLE activity_media (
        id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
        activity_id INT NOT NULL,
        participation_id INT,
        kind VARCHAR(20) NOT NULL CHECK(kind IN ('ILLUSTRATION','PATIENT_PHOTO')),
        caption VARCHAR(250) NOT NULL,
        image_data MEDIUMBLOB NOT NULL CHECK(OCTET_LENGTH(image_data) BETWEEN 1 AND 5242880),
        uploaded_by INT NOT NULL,
        consent_confirmed BOOLEAN NOT NULL DEFAULT FALSE,
        status VARCHAR(20) NOT NULL CHECK(status IN ('PRIVATE','PENDING','APPROVED','REJECTED','REVOKED')),
        reviewed_by INT,
        reviewed_at DATETIME,
        created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
        CHECK((kind='ILLUSTRATION' AND participation_id IS NULL AND status='PRIVATE') OR
               (kind='PATIENT_PHOTO' AND participation_id IS NOT NULL AND consent_confirmed = 1 AND status IN ('PENDING','APPROVED','REJECTED','REVOKED'))),
        CONSTRAINT fk_bp06_media_1 FOREIGN KEY (activity_id) REFERENCES activity(id),
        CONSTRAINT fk_bp06_media_2 FOREIGN KEY (participation_id) REFERENCES activity_participation(id),
        CONSTRAINT fk_bp06_media_3 FOREIGN KEY (uploaded_by) REFERENCES staff(id),
        CONSTRAINT fk_bp06_media_4 FOREIGN KEY (reviewed_by) REFERENCES users(user_id),
        CONSTRAINT fk_bp06_media_5 FOREIGN KEY (participation_id,activity_id) REFERENCES activity_participation(id,activity_id),
        INDEX ix_bp06_media (activity_id, status)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

    CREATE TABLE activity_plan_review (
        id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
        plan_id INT NOT NULL,
        actor_user_id INT NOT NULL,
        decision VARCHAR(20) NOT NULL CHECK(decision IN ('SUBMITTED','APPROVED','REJECTED','CLOSED','REOPENED')),
        note TEXT,
        created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
        CONSTRAINT fk_bp06_plan_review_1 FOREIGN KEY (plan_id) REFERENCES activity_month_plan(id),
        CONSTRAINT fk_bp06_plan_review_2 FOREIGN KEY (actor_user_id) REFERENCES users(user_id),
        INDEX ix_bp06_plan_review (plan_id, created_at)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

    CREATE TABLE activity_review_event (
        id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
        invoice_id INT,
        media_id INT,
        actor_user_id INT NOT NULL,
        decision VARCHAR(20) NOT NULL CHECK(decision IN ('SUBMITTED','RESUBMITTED','APPROVED','REJECTED','REVOKED')),
        note TEXT,
        created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
        CHECK((invoice_id IS NULL) <> (media_id IS NULL)),
        CONSTRAINT fk_bp06_review_event_1 FOREIGN KEY (invoice_id) REFERENCES activity_invoice(id),
        CONSTRAINT fk_bp06_review_event_2 FOREIGN KEY (media_id) REFERENCES activity_media(id),
        CONSTRAINT fk_bp06_review_event_3 FOREIGN KEY (actor_user_id) REFERENCES users(user_id),
        INDEX ix_bp06_review_event (actor_user_id, created_at)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
END$$
DELIMITER ;
CALL dementia_care.bp06_install_v1_8a71();
DROP PROCEDURE dementia_care.bp06_install_v1_8a71();

-- Kiểm tra sau khi cài đặt
SELECT COUNT(*) AS new_tables_expected_6 FROM information_schema.tables
WHERE table_schema = 'dementia_care' AND table_name IN ('activity_month_plan', 'activity_budget_line', 'activity_invoice', 'activity_media', 'activity_plan_review', 'activity_review_event');

SELECT table_name, COUNT(*) AS new_columns
FROM information_schema.columns WHERE table_schema = 'dementia_care' AND (
            (table_name = 'activity' AND column_name IN ('month_plan_id', 'objective', 'materials', 'procedure_steps', 'safety_notes', 'target_level', 'evaluation', 'evaluated_at')) OR
            (table_name = 'activity_participation' AND column_name IN ('caregiver_note', 'memory_observation', 'doctor_note', 'reviewed_by', 'reviewed_at', 'recorded_at', 'doctor_guidance', 'guidance_by', 'guidance_at')))
GROUP BY table_name;

SELECT table_name, constraint_name,
       GROUP_CONCAT(column_name ORDER BY ordinal_position) AS child_columns,
       referenced_table_name,
       GROUP_CONCAT(referenced_column_name ORDER BY ordinal_position) AS parent_columns
FROM information_schema.key_column_usage
WHERE constraint_schema = 'dementia_care' AND LEFT(constraint_name,8) = 'fk_bp06_'
  AND referenced_table_name IS NOT NULL
GROUP BY table_name, constraint_name, referenced_table_name
ORDER BY table_name, constraint_name;
