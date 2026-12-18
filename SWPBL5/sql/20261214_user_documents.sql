USE dementia_care;

CREATE TABLE IF NOT EXISTS user_documents (
    document_id INT PRIMARY KEY AUTO_INCREMENT,
    user_id INT NOT NULL,
    document_type ENUM('AVATAR', 'CERTIFICATE') NOT NULL,
    storage_key VARCHAR(200) NOT NULL UNIQUE,
    original_filename VARCHAR(180) NOT NULL,
    content_type VARCHAR(100) NOT NULL,
    file_size BIGINT NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_user_documents_user_type (user_id, document_type),
    CONSTRAINT fk_user_documents_user
        FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE
);
