
CREATE DATABASE IF NOT EXISTS company_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

CREATE USER IF NOT EXISTS 'lab_user'@'localhost' IDENTIFIED BY 'lab_password';
GRANT SELECT, INSERT, UPDATE, DELETE, CREATE, DROP, REFERENCES ON company_db.* TO 'lab_user'@'localhost';
FLUSH PRIVILEGES;
