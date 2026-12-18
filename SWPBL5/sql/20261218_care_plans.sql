USE dementia_care;

CREATE TABLE IF NOT EXISTS care_plan (
    id INT PRIMARY KEY AUTO_INCREMENT,
    patient_id INT NOT NULL,
    doctor_staff_id INT NOT NULL,
    description TEXT NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_care_plan_patient_created (patient_id, created_at),
    INDEX idx_care_plan_doctor (doctor_staff_id),
    CONSTRAINT fk_care_plan_patient FOREIGN KEY (patient_id)
        REFERENCES patient(id) ON DELETE CASCADE,
    CONSTRAINT fk_care_plan_doctor FOREIGN KEY (doctor_staff_id)
        REFERENCES staff(id) ON DELETE RESTRICT
);
