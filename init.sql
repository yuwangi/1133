CREATE DATABASE IF NOT EXISTS aichat CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE aichat;

CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(255) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL
) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

INSERT INTO users (username, password) VALUES ('admin', '123456');

