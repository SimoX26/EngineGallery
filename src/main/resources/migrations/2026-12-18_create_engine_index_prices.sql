CREATE TABLE IF NOT EXISTS engine_index_prices (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    engine_index_id BIGINT NOT NULL,
    work_description VARCHAR(200) NOT NULL,
    price_eur DECIMAL(10,2) NOT NULL,
    INDEX idx_engine_index_prices_entry (engine_index_id, id),
    CONSTRAINT fk_engine_index_prices_entry FOREIGN KEY (engine_index_id)
        REFERENCES engine_index_entries(id) ON DELETE CASCADE,
    CONSTRAINT chk_engine_index_price_nonnegative CHECK (price_eur >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
