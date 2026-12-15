CREATE TABLE IF NOT EXISTS engine_index_entries (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    cylinder_diameter_mm DECIMAL(6,2) NOT NULL,
    engine_model VARCHAR(120) NULL,
    displacement_cc INT NULL,
    valve_count INT NULL,
    engine_code VARCHAR(1000) NULL,
    duplicate_key BINARY(32) NOT NULL,
    CONSTRAINT uq_engine_index_duplicate UNIQUE (duplicate_key),
    INDEX idx_engine_index_order (cylinder_diameter_mm, displacement_cc, valve_count, id),
    CONSTRAINT chk_engine_index_diameter CHECK (cylinder_diameter_mm > 0),
    CONSTRAINT chk_engine_index_displacement CHECK (displacement_cc > 0),
    CONSTRAINT chk_engine_index_valves CHECK (valve_count > 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
