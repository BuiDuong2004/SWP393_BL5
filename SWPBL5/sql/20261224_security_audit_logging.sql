USE dementia_care;

CREATE TABLE IF NOT EXISTS login_history (
    login_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id INT NULL,
    attempted_email VARCHAR(255) NULL,
    ip_address VARCHAR(45) NULL,
    user_agent VARCHAR(512) NULL,
    status ENUM('SUCCESS', 'FAILED') NOT NULL,
    failure_reason VARCHAR(120) NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_login_history_user_created (user_id, created_at),
    INDEX idx_login_history_email_created (attempted_email(100), created_at),
    INDEX idx_login_history_status_created (status, created_at),
    INDEX idx_login_history_ip_created (ip_address, created_at),
    INDEX idx_login_history_created (created_at),
    CONSTRAINT fk_login_history_user FOREIGN KEY (user_id)
        REFERENCES users(user_id) ON DELETE SET NULL
);

CREATE TABLE IF NOT EXISTS audit_logs (
    log_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id INT NULL,
    actor_role VARCHAR(30) NULL,
    action VARCHAR(80) NOT NULL,
    resource_type VARCHAR(80) NULL,
    resource_id VARCHAR(180) NULL,
    http_method VARCHAR(10) NULL,
    ip_address VARCHAR(45) NULL,
    user_agent VARCHAR(512) NULL,
    status VARCHAR(20) NOT NULL,
    details TEXT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_audit_user_created (user_id, created_at),
    INDEX idx_audit_action_created (action, created_at),
    INDEX idx_audit_status_created (status, created_at),
    INDEX idx_audit_ip_created (ip_address, created_at),
    INDEX idx_audit_created (created_at),
    CONSTRAINT fk_audit_logs_user FOREIGN KEY (user_id)
        REFERENCES users(user_id) ON DELETE SET NULL
);
