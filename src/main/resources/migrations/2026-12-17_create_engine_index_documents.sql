CREATE TABLE IF NOT EXISTS engine_index_documents (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    engine_index_id BIGINT NOT NULL,
    filename VARCHAR(255) NOT NULL,
    content LONGBLOB NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_engine_index_documents_entry (engine_index_id, id),
    CONSTRAINT fk_engine_index_documents_entry FOREIGN KEY (engine_index_id)
        REFERENCES engine_index_entries(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
