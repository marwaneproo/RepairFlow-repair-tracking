-- Tables du module Réparation (préfixe repair_ pour ne pas gêner les autres modules)
CREATE TABLE IF NOT EXISTS repair_orders (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    client_name VARCHAR(100) NOT NULL,
    phone       VARCHAR(20)  NOT NULL,
    advance     DECIMAL(10,2) NOT NULL,
    owner_name  VARCHAR(100) NOT NULL,
    created_at  DATETIME NOT NULL
) DEFAULT CHARSET = utf8mb4;

CREATE TABLE IF NOT EXISTS repair_devices (
    id   BIGINT AUTO_INCREMENT PRIMARY KEY,
    type VARCHAR(40) NOT NULL
) DEFAULT CHARSET = utf8mb4;

CREATE TABLE IF NOT EXISTS repair_items (
    id        BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id  BIGINT NOT NULL,
    device_id BIGINT NOT NULL,
    position  INT NOT NULL,
    cause     VARCHAR(255) NOT NULL,
    cost      DECIMAL(10,2) NOT NULL,
    status    VARCHAR(20) NOT NULL,
    FOREIGN KEY (order_id) REFERENCES repair_orders (id),
    FOREIGN KEY (device_id) REFERENCES repair_devices (id)
) DEFAULT CHARSET = utf8mb4;

CREATE TABLE IF NOT EXISTS repair_tracking_codes (
    code     VARCHAR(30) PRIMARY KEY,
    order_id BIGINT NOT NULL UNIQUE,
    FOREIGN KEY (order_id) REFERENCES repair_orders (id)
) DEFAULT CHARSET = utf8mb4;

CREATE TABLE IF NOT EXISTS repair_status_history (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id   BIGINT NOT NULL,
    event_time DATETIME NOT NULL,
    title      VARCHAR(100) NOT NULL,
    detail     VARCHAR(255) NOT NULL,
    status     VARCHAR(20),
    FOREIGN KEY (order_id) REFERENCES repair_orders (id)
) DEFAULT CHARSET = utf8mb4;
