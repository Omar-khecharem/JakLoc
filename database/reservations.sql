-- JakLoc – reservations module
-- Run this after jakloc.sql (users and vehicles tables must exist first).

USE jakloc;

CREATE TABLE IF NOT EXISTS reservations (
    id          BIGINT        NOT NULL AUTO_INCREMENT,
    user_id     BIGINT        NOT NULL,
    vehicle_id  BIGINT        NOT NULL,
    start_date  DATE          NOT NULL,
    end_date    DATE          NOT NULL,
    total_price DECIMAL(10,2) NOT NULL,
    status      VARCHAR(20)   NOT NULL DEFAULT 'PENDING',
    created_at  DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    FOREIGN KEY (user_id)    REFERENCES users(id),
    FOREIGN KEY (vehicle_id) REFERENCES vehicles(id),
    KEY idx_reservations_status (status),
    KEY idx_reservations_user   (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Demo reservations (safe to re-run: INSERT IGNORE).
-- Requires the demo users (id 1, 2) and vehicles (id 1..8) from jakloc.sql.
INSERT IGNORE INTO reservations (id, user_id, vehicle_id, start_date, end_date, total_price, status, created_at) VALUES
(1, 2, 1, '2025-08-01', '2025-08-04', 1560.00, 'PENDING',   NOW()),
(2, 2, 3, '2025-08-10', '2025-08-13', 1020.00, 'CONFIRMED', NOW()),
(3, 2, 6, '2025-08-20', '2025-08-22',  360.00, 'REJECTED',  NOW());
