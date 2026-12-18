-- ============================================================================
-- Migration & Dữ liệu mẫu cho:
--   1) Phân công nhân viên y tế theo phòng (room_staff)
--   2) Quản lý & chốt lịch trực 3 ca 8 tiếng (shift_week_schedule)
--   3) Nguyện vọng nghỉ phép (shift_leave_preference)
--   4) Yêu cầu đổi ca giữa nhân viên cùng vai trò (shift_swap_request)
-- ============================================================================

USE dementia_care;

-- 1. Bảng phân công Bác sĩ / Y tá / Điều dưỡng phụ trách theo từng phòng
CREATE TABLE IF NOT EXISTS room_staff (
  id               INT AUTO_INCREMENT PRIMARY KEY,
  room_id          INT NOT NULL,
  staff_id         INT NOT NULL,
  staff_role       ENUM('DOCTOR','NURSE','CAREGIVER') NOT NULL,
  from_date        DATE NOT NULL,
  to_date          DATE NULL,
  assigned_by      INT NULL,
  note             VARCHAR(255) NULL,
  -- Mỗi phòng chỉ có tối đa 1 người đang phụ trách (to_date IS NULL) cho mỗi vai trò
  active_room_role VARCHAR(30) GENERATED ALWAYS AS (IF(to_date IS NULL, CONCAT(room_id, '-', staff_role), NULL)) STORED,
  UNIQUE KEY uq_active_room_role (active_room_role),
  KEY ix_rs_staff (staff_id, to_date),
  CONSTRAINT fk_rs_room     FOREIGN KEY (room_id)     REFERENCES room(id),
  CONSTRAINT fk_rs_staff    FOREIGN KEY (staff_id)    REFERENCES staff(id),
  CONSTRAINT fk_rs_assigner FOREIGN KEY (assigned_by) REFERENCES staff(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 2. Bảng quản lý trạng thái lập & chốt lịch theo tuần + định mức tối thiểu mỗi ca
CREATE TABLE IF NOT EXISTS shift_week_schedule (
  id              INT AUTO_INCREMENT PRIMARY KEY,
  week_start_date DATE NOT NULL UNIQUE COMMENT 'Ngày Thứ Hai đầu tuần',
  status          ENUM('DRAFT','LOCKED') NOT NULL DEFAULT 'DRAFT',
  min_doctor      TINYINT UNSIGNED NOT NULL DEFAULT 1,
  min_nurse       TINYINT UNSIGNED NOT NULL DEFAULT 1,
  min_caregiver   TINYINT UNSIGNED NOT NULL DEFAULT 1,
  locked_by       INT NULL,
  locked_at       DATETIME NULL,
  note            VARCHAR(255) NULL,
  CONSTRAINT fk_sws_locker FOREIGN KEY (locked_by) REFERENCES staff(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 3. Bảng nguyện vọng / đăng ký nghỉ của nhân viên y tế
CREATE TABLE IF NOT EXISTS shift_leave_preference (
  id           INT AUTO_INCREMENT PRIMARY KEY,
  staff_id     INT NOT NULL,
  leave_date   DATE NOT NULL,
  shift_type   ENUM('MORNING','AFTERNOON','NIGHT','ALL_DAY') NOT NULL DEFAULT 'ALL_DAY',
  reason       VARCHAR(255) NOT NULL,
  status       ENUM('PENDING','APPROVED','REJECTED') NOT NULL DEFAULT 'PENDING',
  reviewed_by  INT NULL,
  reviewed_at  DATETIME NULL,
  created_at   DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  KEY ix_slp_date (leave_date, status),
  CONSTRAINT fk_slp_staff    FOREIGN KEY (staff_id)    REFERENCES staff(id),
  CONSTRAINT fk_slp_reviewer FOREIGN KEY (reviewed_by) REFERENCES staff(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 4. Bảng yêu cầu đổi ca cho nhau giữa 2 nhân viên cùng vai trò
CREATE TABLE IF NOT EXISTS shift_swap_request (
  id                 INT AUTO_INCREMENT PRIMARY KEY,
  requester_shift_id INT NOT NULL,
  target_shift_id    INT NOT NULL,
  requester_staff_id INT NOT NULL,
  target_staff_id    INT NOT NULL,
  reason             VARCHAR(255) NOT NULL,
  status             ENUM('PENDING_PEER','PENDING_MANAGER','APPROVED','REJECTED','CANCELLED') NOT NULL DEFAULT 'PENDING_PEER',
  reviewed_by        INT NULL,
  reviewed_at        DATETIME NULL,
  created_at         DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  KEY ix_ssr_status (status),
  CONSTRAINT fk_ssr_req_shift FOREIGN KEY (requester_shift_id) REFERENCES work_shift(id),
  CONSTRAINT fk_ssr_tgt_shift FOREIGN KEY (target_shift_id)    REFERENCES work_shift(id),
  CONSTRAINT fk_ssr_req_staff FOREIGN KEY (requester_staff_id) REFERENCES staff(id),
  CONSTRAINT fk_ssr_tgt_staff FOREIGN KEY (target_staff_id)    REFERENCES staff(id),
  CONSTRAINT fk_ssr_reviewer  FOREIGN KEY (reviewed_by)        REFERENCES staff(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- DỮ LIỆU MẪU ĐỂ TEST PHÂN QUYỀN ADMIN/MANAGER, PHÂN CÔNG PHÒNG & XẾP CA TRỰC
-- (Mật khẩu đăng nhập các tài khoản mẫu: 123456)
-- ============================================================================

INSERT IGNORE INTO users (username, password, full_name, email, phone, role_id, status)
SELECT u.username, '123456', u.full_name, u.email, u.phone, r.role_id, 'ACTIVE'
FROM (
    SELECT 'admin01'     AS username, 'Quản Trị Hệ Thống'     AS full_name, 'admin01@dementiacare.local'     AS email, '0900000000' AS phone, 'ADMIN'     AS role_name UNION ALL
    SELECT 'manager01',               'Nguyễn Văn Quản Lý',                  'manager01@dementiacare.local',            '0900000001',           'MANAGER'                UNION ALL
    SELECT 'doctor01',                'BS. Trần Minh Đức',                   'doctor01@dementiacare.local',             '0900000011',           'DOCTOR'                 UNION ALL
    SELECT 'doctor02',                'BS. Lê Thu Hà',                       'doctor02@dementiacare.local',             '0900000012',           'DOCTOR'                 UNION ALL
    SELECT 'nurse01',                 'YT. Phạm Thị Mai',                    'nurse01@dementiacare.local',              '0900000021',           'NURSE'                  UNION ALL
    SELECT 'nurse02',                 'YT. Nguyễn Hoàng Long',               'nurse02@dementiacare.local',              '0900000022',           'NURSE'                  UNION ALL
    SELECT 'caregiver01',             'CS. Vũ Thị Lan',                      'caregiver01@dementiacare.local',          '0900000031',           'CAREGIVER'              UNION ALL
    SELECT 'caregiver02',             'CS. Đặng Văn Tùng',                   'caregiver02@dementiacare.local',          '0900000032',           'CAREGIVER'              UNION ALL
    SELECT 'caregiver03',             'CS. Bùi Ngọc Ánh',                    'caregiver03@dementiacare.local',          '0900000033',           'CAREGIVER'
) u
JOIN roles r ON r.role_name = u.role_name;

UPDATE users
SET password = '123456', status = 'ACTIVE'
WHERE email IN (
    'admin01@dementiacare.local', 'manager01@dementiacare.local',
    'doctor01@dementiacare.local', 'doctor02@dementiacare.local',
    'nurse01@dementiacare.local', 'nurse02@dementiacare.local',
    'caregiver01@dementiacare.local', 'caregiver02@dementiacare.local', 'caregiver03@dementiacare.local'
);

INSERT IGNORE INTO staff (user_id, staff_code, job_title, specialty, license_no, hire_date, max_patients, employment_status)
SELECT u.user_id, s.staff_code, s.job_title, s.specialty, s.license_no, DATE_SUB(CURDATE(), INTERVAL 180 DAY), s.max_patients, 'WORKING'
FROM (
    SELECT 'manager01@dementiacare.local'   AS email, 'STF-MGR-01' AS staff_code, 'Quản lý khoa'       AS job_title, 'Điều hành trung tâm' AS specialty, NULL         AS license_no, NULL AS max_patients UNION ALL
    SELECT 'doctor01@dementiacare.local',             'STF-DOC-01',               'Bác sĩ điều trị',   'Lão khoa & Thần kinh', 'BS-001245',                    NULL UNION ALL
    SELECT 'doctor02@dementiacare.local',             'STF-DOC-02',               'Bác sĩ điều trị',   'Tâm thần kinh',        'BS-001889',                    NULL UNION ALL
    SELECT 'nurse01@dementiacare.local',              'STF-NUR-01',               'Y tá điều dưỡng',   'Chăm sóc nội trú',     'YT-003410',                    6    UNION ALL
    SELECT 'nurse02@dementiacare.local',              'STF-NUR-02',               'Y tá điều dưỡng',   'Theo dõi sinh hiệu',   'YT-003599',                    6    UNION ALL
    SELECT 'caregiver01@dementiacare.local',          'STF-CG-01',                'Nhân viên chăm sóc','Sa sút trí tuệ',       NULL,                           4    UNION ALL
    SELECT 'caregiver02@dementiacare.local',          'STF-CG-02',                'Nhân viên chăm sóc','Hỗ trợ sinh hoạt',     NULL,                           4    UNION ALL
    SELECT 'caregiver03@dementiacare.local',          'STF-CG-03',                'Nhân viên chăm sóc','Phục hồi chức năng',   NULL,                           4
) s
JOIN users u ON u.email = s.email;

SET @mgr_staff_id = (SELECT s.id FROM staff s JOIN users u ON u.user_id = s.user_id WHERE u.email = 'manager01@dementiacare.local' LIMIT 1);

-- Phân công mẫu nhân viên phụ trách theo phòng chăm sóc (P101, P102, P201, P202)
INSERT INTO room_staff (room_id, staff_id, staff_role, from_date, to_date, assigned_by, note)
SELECT r.id, st.id, x.staff_role, DATE_SUB(CURDATE(), INTERVAL 10 DAY), NULL, @mgr_staff_id, x.note
FROM (
    SELECT 'P101' AS rcode, 'STF-DOC-01' AS scode, 'DOCTOR'    AS staff_role, 'Phụ trách chuyên môn khu tầng 1' AS note UNION ALL
    SELECT 'P101',          'STF-NUR-01',          'NURSE',                   'Phụ trách y lệnh phòng P101'             UNION ALL
    SELECT 'P101',          'STF-CG-01',           'CAREGIVER',               'Chăm sóc sinh hoạt phòng P101'           UNION ALL
    SELECT 'P102',          'STF-DOC-01',          'DOCTOR',                  'Phụ trách chuyên môn khu tầng 1'         UNION ALL
    SELECT 'P102',          'STF-NUR-01',          'NURSE',                   'Phụ trách y lệnh phòng P102'             UNION ALL
    SELECT 'P102',          'STF-CG-02',           'CAREGIVER',               'Chăm sóc sinh hoạt phòng P102'           UNION ALL
    SELECT 'P201',          'STF-DOC-02',          'DOCTOR',                  'Phụ trách chuyên môn khu tầng 2'         UNION ALL
    SELECT 'P201',          'STF-NUR-02',          'NURSE',                   'Phụ trách y lệnh phòng P201'             UNION ALL
    SELECT 'P201',          'STF-CG-03',           'CAREGIVER',               'Chăm sóc sinh hoạt phòng P201'           UNION ALL
    SELECT 'P202',          'STF-DOC-02',          'DOCTOR',                  'Phụ trách chuyên môn khu tầng 2'         UNION ALL
    SELECT 'P202',          'STF-NUR-02',          'NURSE',                   'Phụ trách y lệnh phòng P202'
) x
JOIN room r   ON r.room_code = x.rcode
JOIN staff st ON st.staff_code = x.scode
WHERE NOT EXISTS (
    SELECT 1 FROM room_staff rs
    WHERE rs.room_id = r.id AND rs.staff_role = x.staff_role AND rs.to_date IS NULL
);

-- Tuần hiện tại (bắt đầu từ Thứ 2): tạo bản nháp mặc định và một số nguyện vọng nghỉ mẫu
SET @week_monday = DATE_SUB(CURDATE(), INTERVAL WEEKDAY(CURDATE()) DAY);

INSERT IGNORE INTO shift_week_schedule (week_start_date, status, min_doctor, min_nurse, min_caregiver, note)
VALUES (@week_monday, 'DRAFT', 1, 1, 1, 'Lịch trực 3 ca 8 tiếng mặc định');

-- Nguyện vọng nghỉ mẫu trong tuần hiện tại
INSERT INTO shift_leave_preference (staff_id, leave_date, shift_type, reason, status, reviewed_by, reviewed_at)
SELECT st.id, DATE_ADD(@week_monday, INTERVAL 5 DAY), 'ALL_DAY', 'Việc gia đình cuối tuần', 'APPROVED', @mgr_staff_id, NOW()
FROM staff st
WHERE st.staff_code = 'STF-CG-02'
  AND NOT EXISTS (
      SELECT 1 FROM shift_leave_preference slp
      WHERE slp.staff_id = st.id AND slp.leave_date = DATE_ADD(@week_monday, INTERVAL 5 DAY)
  );

INSERT INTO shift_leave_preference (staff_id, leave_date, shift_type, reason, status)
SELECT st.id, DATE_ADD(@week_monday, INTERVAL 4 DAY), 'NIGHT', 'Xin nghỉ ca đêm thứ 6 do khám định kỳ', 'PENDING'
FROM staff st
WHERE st.staff_code = 'STF-NUR-02'
  AND NOT EXISTS (
      SELECT 1 FROM shift_leave_preference slp
      WHERE slp.staff_id = st.id AND slp.leave_date = DATE_ADD(@week_monday, INTERVAL 4 DAY)
  );

-- Ca trực mẫu ngoài giờ hành chính (T2-T6: Chiều & Đêm; T7-CN: Sáng, Chiều, Đêm)
-- Xóa các ca Sáng T2-T6 mẫu cũ nếu từng chạy bản trước đó
DELETE ssr FROM shift_swap_request ssr
JOIN work_shift ws ON ws.id = ssr.requester_shift_id OR ws.id = ssr.target_shift_id
WHERE WEEKDAY(ws.shift_date) < 5 AND ws.shift_type = 'MORNING';

DELETE FROM work_shift
WHERE WEEKDAY(shift_date) < 5 AND shift_type = 'MORNING';

INSERT IGNORE INTO work_shift (staff_id, shift_date, shift_type, start_time, end_time, status, note)
SELECT st.id, DATE_ADD(@week_monday, INTERVAL w.day_offset DAY), w.shift_type, w.start_time, w.end_time, 'SCHEDULED', w.note
FROM (
    SELECT 0 AS day_offset, 'AFTERNOON' AS shift_type, '14:00:00' AS start_time, '22:00:00' AS end_time, 'STF-DOC-01' AS scode, 'Trực chiều T2 (ngoài giờ HC)' AS note UNION ALL
    SELECT 0,               'AFTERNOON',               '14:00:00',               '22:00:00',             'STF-NUR-01',          'Trực chiều T2 (ngoài giờ HC)' UNION ALL
    SELECT 0,               'AFTERNOON',               '14:00:00',               '22:00:00',             'STF-CG-01',           'Trực chiều T2 (ngoài giờ HC)' UNION ALL
    SELECT 0,               'NIGHT',                   '22:00:00',               '06:00:00',             'STF-DOC-02',          'Trực đêm T2'                  UNION ALL
    SELECT 0,               'NIGHT',                   '22:00:00',               '06:00:00',             'STF-NUR-02',          'Trực đêm T2'                  UNION ALL
    SELECT 0,               'NIGHT',                   '22:00:00',               '06:00:00',             'STF-CG-03',           'Trực đêm T2'                  UNION ALL
    SELECT 1,               'AFTERNOON',               '14:00:00',               '22:00:00',             'STF-DOC-01',          'Trực chiều T3'                UNION ALL
    SELECT 1,               'AFTERNOON',               '14:00:00',               '22:00:00',             'STF-NUR-01',          'Trực chiều T3'                UNION ALL
    SELECT 1,               'AFTERNOON',               '14:00:00',               '22:00:00',             'STF-CG-02',           'Trực chiều T3'                UNION ALL
    SELECT 1,               'NIGHT',                   '22:00:00',               '06:00:00',             'STF-DOC-02',          'Trực đêm T3'                  UNION ALL
    SELECT 1,               'NIGHT',                   '22:00:00',               '06:00:00',             'STF-NUR-02',          'Trực đêm T3'                  UNION ALL
    SELECT 1,               'NIGHT',                   '22:00:00',               '06:00:00',             'STF-CG-03',           'Trực đêm T3'                  UNION ALL
    SELECT 3,               'AFTERNOON',               '14:00:00',               '22:00:00',             'STF-CG-02',           'Trực chiều T5'                UNION ALL
    SELECT 5,               'MORNING',                 '06:00:00',               '14:00:00',             'STF-DOC-01',          'Trực sáng Thứ 7'              UNION ALL
    SELECT 5,               'MORNING',                 '06:00:00',               '14:00:00',             'STF-NUR-01',          'Trực sáng Thứ 7'              UNION ALL
    SELECT 5,               'MORNING',                 '06:00:00',               '14:00:00',             'STF-CG-01',           'Trực sáng Thứ 7'
) w
JOIN staff st ON st.staff_code = w.scode;

-- Yêu cầu đổi ca mẫu giữa 2 Chăm sóc viên cùng vai trò (đang chờ Manager duyệt)
INSERT INTO shift_swap_request (requester_shift_id, target_shift_id, requester_staff_id, target_staff_id, reason, status)
SELECT ws1.id, ws2.id, s1.id, s2.id, 'Xin đổi ca chiều thứ 2 sang chiều thứ 5 do có việc gia đình', 'PENDING_MANAGER'
FROM staff s1
JOIN staff s2 ON s2.staff_code = 'STF-CG-02'
JOIN work_shift ws1 ON ws1.staff_id = s1.id AND ws1.shift_date = @week_monday AND ws1.shift_type = 'AFTERNOON'
JOIN work_shift ws2 ON ws2.staff_id = s2.id AND ws2.shift_date = DATE_ADD(@week_monday, INTERVAL 3 DAY) AND ws2.shift_type = 'AFTERNOON'
WHERE s1.staff_code = 'STF-CG-01'
  AND NOT EXISTS (
      SELECT 1 FROM shift_swap_request ssr
      WHERE ssr.requester_shift_id = ws1.id AND ssr.target_shift_id = ws2.id
  );
