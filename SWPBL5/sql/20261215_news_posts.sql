USE dementia_care;

CREATE TABLE IF NOT EXISTS news_posts (
    post_id INT PRIMARY KEY AUTO_INCREMENT,
    author_user_id INT NOT NULL,
    title VARCHAR(180) NOT NULL,
    summary VARCHAR(500) NOT NULL,
    content TEXT NOT NULL,
    image_storage_key VARCHAR(180) NOT NULL,
    image_content_type VARCHAR(40) NOT NULL,
    image_original_filename VARCHAR(180) NOT NULL,
    status ENUM('PENDING', 'PUBLISHED', 'REJECTED') NOT NULL DEFAULT 'PENDING',
    reviewer_user_id INT NULL,
    review_note VARCHAR(500) NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    reviewed_at TIMESTAMP NULL DEFAULT NULL,
    published_at TIMESTAMP NULL DEFAULT NULL,
    INDEX idx_news_posts_status_published (status, published_at),
    INDEX idx_news_posts_author_created (author_user_id, created_at),
    CONSTRAINT fk_news_posts_author FOREIGN KEY (author_user_id)
        REFERENCES users(user_id) ON DELETE CASCADE,
    CONSTRAINT fk_news_posts_reviewer FOREIGN KEY (reviewer_user_id)
        REFERENCES users(user_id) ON DELETE SET NULL
);
