CREATE DATABASE IF NOT EXISTS campus_lost_found;
USE campus_lost_found;

CREATE TABLE IF NOT EXISTS users (
 id INT AUTO_INCREMENT PRIMARY KEY,
 full_name VARCHAR(100) NOT NULL,
 email VARCHAR(120) NOT NULL UNIQUE,
 password VARCHAR(255) NOT NULL,
 role ENUM('STUDENT','ADMIN') NOT NULL DEFAULT 'STUDENT'
);

CREATE TABLE IF NOT EXISTS items (
 id INT AUTO_INCREMENT PRIMARY KEY,
 title VARCHAR(120) NOT NULL,
 category VARCHAR(60) NOT NULL,
 description TEXT,
 location VARCHAR(120) NOT NULL,
 item_type ENUM('LOST','FOUND') NOT NULL,
 status ENUM('OPEN','CLAIM_PENDING','CLAIMED','CLOSED') NOT NULL DEFAULT 'OPEN',
 reported_by INT NOT NULL,
 created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
 FOREIGN KEY (reported_by) REFERENCES users(id)
);

CREATE TABLE IF NOT EXISTS claims (
 id INT AUTO_INCREMENT PRIMARY KEY,
 item_id INT NOT NULL,
 claimant_id INT NOT NULL,
 message TEXT NOT NULL,
 status ENUM('PENDING','APPROVED','REJECTED') NOT NULL DEFAULT 'PENDING',
 created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
 FOREIGN KEY (item_id) REFERENCES items(id),
 FOREIGN KEY (claimant_id) REFERENCES users(id)
);

-- Create an administrator after registering a normal account, then run:
-- UPDATE users SET role='ADMIN' WHERE email='admin@campus.edu';
