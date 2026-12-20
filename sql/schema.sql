CREATE DATABASE IF NOT EXISTS blood_donor_finder
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE blood_donor_finder;

CREATE TABLE IF NOT EXISTS users (
    user_id INT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(120) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    role ENUM('DONOR', 'SEEKER', 'ADMIN') NOT NULL,
    dob DATE NULL,
    gender VARCHAR(20) NULL,
    mobile VARCHAR(25) NOT NULL,
    address VARCHAR(255) NULL,
    city VARCHAR(100) NOT NULL,
    state VARCHAR(100) NOT NULL,
    pin_code VARCHAR(15) NOT NULL,
    profile_image VARCHAR(255) NULL,
    status ENUM('Active', 'Inactive') NOT NULL DEFAULT 'Active',
    notify_email TINYINT(1) NOT NULL DEFAULT 1,
    notify_urgent TINYINT(1) NOT NULL DEFAULT 1,
    privacy_public_profile TINYINT(1) NOT NULL DEFAULT 1,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_users_role_city (role, city),
    INDEX idx_users_status (status)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS donor_details (
    donor_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL UNIQUE,
    donor_code VARCHAR(25) NOT NULL UNIQUE,
    blood_group ENUM('A+', 'A-', 'B+', 'B-', 'AB+', 'AB-', 'O+', 'O-') NOT NULL,
    last_donation_date DATE NULL,
    availability_status ENUM('Available to Donate', 'Unavailable') NOT NULL DEFAULT 'Available to Donate',
    total_donations INT NOT NULL DEFAULT 0,
    CONSTRAINT fk_donor_user FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE,
    INDEX idx_donor_bg_avail (blood_group, availability_status)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS seeker_details (
    seeker_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL UNIQUE,
    seeker_code VARCHAR(25) NOT NULL UNIQUE,
    blood_group_required ENUM('A+', 'A-', 'B+', 'B-', 'AB+', 'AB-', 'O+', 'O-') NOT NULL,
    hospital_name VARCHAR(160) NOT NULL,
    patient_name VARCHAR(120) NOT NULL,
    units_required INT NOT NULL DEFAULT 1,
    required_date DATE NULL,
    CONSTRAINT fk_seeker_user FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS admin_details (
    admin_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL UNIQUE,
    admin_code VARCHAR(25) NOT NULL UNIQUE,
    department VARCHAR(120) NOT NULL DEFAULT 'Blood Bank Operations',
    designation VARCHAR(120) NOT NULL DEFAULT 'Administrator',
    joined_date DATE NOT NULL,
    CONSTRAINT fk_admin_user FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS blood_requests (
    request_id INT AUTO_INCREMENT PRIMARY KEY,
    request_code VARCHAR(25) NOT NULL UNIQUE,
    requester_user_id INT NOT NULL,
    patient_name VARCHAR(120) NOT NULL,
    blood_group ENUM('A+', 'A-', 'B+', 'B-', 'AB+', 'AB-', 'O+', 'O-') NOT NULL,
    hospital_name VARCHAR(160) NOT NULL,
    city VARCHAR(100) NOT NULL,
    units_required INT NOT NULL DEFAULT 1,
    required_date DATE NOT NULL,
    urgency ENUM('Emergency', 'Normal') NOT NULL DEFAULT 'Normal',
    status ENUM('Pending', 'In Progress', 'Completed', 'Cancelled') NOT NULL DEFAULT 'Pending',
    notes VARCHAR(500) NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_request_user FOREIGN KEY (requester_user_id) REFERENCES users(user_id) ON DELETE CASCADE,
    INDEX idx_req_status (status),
    INDEX idx_req_bg (blood_group)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS bloodstock (
    stock_id INT AUTO_INCREMENT PRIMARY KEY,
    blood_group ENUM('A+', 'A-', 'B+', 'B-', 'AB+', 'AB-', 'O+', 'O-') NOT NULL UNIQUE,
    units_available INT NOT NULL DEFAULT 0,
    last_updated TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB;

INSERT IGNORE INTO bloodstock (blood_group, units_available) VALUES
('A+', 0), ('A-', 0), ('B+', 0), ('B-', 0),
('AB+', 0), ('AB-', 0), ('O+', 0), ('O-', 0);

CREATE TABLE IF NOT EXISTS donation_camps (
    camp_id INT AUTO_INCREMENT PRIMARY KEY,
    camp_name VARCHAR(160) NOT NULL,
    camp_date DATE NOT NULL,
    camp_time VARCHAR(60) NOT NULL,
    location VARCHAR(200) NOT NULL,
    city VARCHAR(100) NOT NULL,
    description TEXT NULL,
    image_path VARCHAR(255) NULL,
    status ENUM('Registration Open', 'Closed', 'Completed') NOT NULL DEFAULT 'Registration Open',
    created_by INT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_camp_creator FOREIGN KEY (created_by) REFERENCES users(user_id) ON DELETE SET NULL,
    INDEX idx_camp_date (camp_date)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS camp_registrations (
    registration_id INT AUTO_INCREMENT PRIMARY KEY,
    camp_id INT NOT NULL,
    user_id INT NOT NULL,
    registered_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uq_camp_user (camp_id, user_id),
    CONSTRAINT fk_reg_camp FOREIGN KEY (camp_id) REFERENCES donation_camps(camp_id) ON DELETE CASCADE,
    CONSTRAINT fk_reg_user FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS notifications (
    notification_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NULL,
    title VARCHAR(160) NOT NULL,
    message VARCHAR(500) NOT NULL,
    category ENUM('Urgent Blood Request', 'Donation Camp Alert', 'System Update') NOT NULL DEFAULT 'System Update',
    is_read TINYINT(1) NOT NULL DEFAULT 0,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_notif_user FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE,
    INDEX idx_notif_created (created_at)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS announcements (
    announcement_id INT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(160) NOT NULL,
    category ENUM('Emergency', 'Camp', 'Awareness') NOT NULL DEFAULT 'Awareness',
    blood_group VARCHAR(10) NULL,
    location VARCHAR(200) NULL,
    details TEXT NOT NULL,
    posted_date DATE NOT NULL,
    camp_id INT NULL,
    CONSTRAINT fk_ann_camp FOREIGN KEY (camp_id) REFERENCES donation_camps(camp_id) ON DELETE SET NULL,
    INDEX idx_ann_date (posted_date)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS donations (
    donation_id INT AUTO_INCREMENT PRIMARY KEY,
    donor_user_id INT NOT NULL,
    request_id INT NULL,
    camp_id INT NULL,
    blood_group ENUM('A+', 'A-', 'B+', 'B-', 'AB+', 'AB-', 'O+', 'O-') NOT NULL,
    units INT NOT NULL DEFAULT 1,
    donation_date DATE NOT NULL,
    location VARCHAR(200) NOT NULL,
    CONSTRAINT fk_don_user FOREIGN KEY (donor_user_id) REFERENCES users(user_id) ON DELETE CASCADE,
    CONSTRAINT fk_don_req FOREIGN KEY (request_id) REFERENCES blood_requests(request_id) ON DELETE SET NULL,
    CONSTRAINT fk_don_camp FOREIGN KEY (camp_id) REFERENCES donation_camps(camp_id) ON DELETE SET NULL
) ENGINE=InnoDB;
