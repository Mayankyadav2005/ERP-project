-- ======================================
-- AUTH DB SCHEMA
-- Database for authentication only
-- ======================================

CREATE DATABASE IF NOT EXISTS auth_db;
USE auth_db;

-- Drop existing table if exists
DROP TABLE IF EXISTS users_auth;

-- Users Authentication Table
CREATE TABLE users_auth (
    user_id INT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    role ENUM('STUDENT', 'INSTRUCTOR', 'ADMIN') NOT NULL,
    status ENUM('ACTIVE', 'LOCKED', 'INACTIVE') DEFAULT 'ACTIVE',
    failed_login_attempts INT DEFAULT 0,
    last_login TIMESTAMP NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_username (username),
    INDEX idx_role (role)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Insert default admin user (password: admin123)
-- Note: This is the bcrypt hash for "admin123"
INSERT INTO users_auth (username, password_hash, role, status) VALUES
('admin1', '$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/LewY5lXy0pUGqF5ZG', 'ADMIN', 'ACTIVE');

SELECT 'Auth DB schema created successfully!' AS message;
