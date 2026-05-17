CREATE TABLE IF NOT EXISTS post_draft (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  post_id BIGINT NOT NULL,
  content TEXT,
  save_time DATETIME NOT NULL,
  INDEX idx_post_id (post_id)
);
