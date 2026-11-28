
CREATE DATABASE IF NOT EXISTS healthcare_db;
USE healthcare_db;

CREATE TABLE person_login (
                              id INT AUTO_INCREMENT PRIMARY KEY,
                              username VARCHAR(50) UNIQUE NOT NULL,
                              password_hash VARCHAR(128) NOT NULL,
                              salt VARCHAR(64) NOT NULL,
                              role ENUM('ADMIN','DOCTOR','PATIENT') NOT NULL,
                              ref_id INT NULL
);

CREATE TABLE patient (
                         id INT AUTO_INCREMENT PRIMARY KEY,
                         name VARCHAR(100) NOT NULL,
                         age INT NOT NULL,
                         gender VARCHAR(10),
                         phone VARCHAR(15) NOT NULL,
                         email VARCHAR(100),
                         priority_type ENUM('NORMAL','SENIOR','EMERGENCY') DEFAULT 'NORMAL'
);

CREATE TABLE doctor (
                        id INT AUTO_INCREMENT PRIMARY KEY,
                        name VARCHAR(100) NOT NULL,
                        specialty VARCHAR(30) NOT NULL,
                        phone VARCHAR(15),
                        email VARCHAR(100),
                        experience_years INT DEFAULT 0,
                        consultation_fee DECIMAL(8,2) DEFAULT 0
);

CREATE TABLE time_slot (
                           id INT AUTO_INCREMENT PRIMARY KEY,
                           doctor_id INT NOT NULL,
                           slot_date DATE NOT NULL,
                           start_time TIME NOT NULL,
                           end_time TIME NOT NULL,
                           is_booked BOOLEAN DEFAULT FALSE,
                           UNIQUE KEY uq_slot (doctor_id, slot_date, start_time),
                           FOREIGN KEY (doctor_id) REFERENCES doctor(id)
);

CREATE TABLE appointment (
                             id INT AUTO_INCREMENT PRIMARY KEY,
                             patient_id INT NOT NULL,
                             doctor_id INT NOT NULL,
                             slot_id INT NOT NULL,
                             status ENUM('BOOKED','CANCELLED','COMPLETED') DEFAULT 'BOOKED',
                             priority_flag BOOLEAN DEFAULT FALSE,
                             booked_on DATETIME DEFAULT CURRENT_TIMESTAMP,
                             FOREIGN KEY (patient_id) REFERENCES patient(id),
                             FOREIGN KEY (doctor_id) REFERENCES doctor(id),
                             FOREIGN KEY (slot_id) REFERENCES time_slot(id)
);

CREATE TABLE consultation_record (
                                     id INT AUTO_INCREMENT PRIMARY KEY,
                                     appointment_id INT NOT NULL,
                                     diagnosis TEXT,
                                     prescription TEXT,
                                     notes TEXT,
                                     record_date DATE DEFAULT (CURRENT_DATE),
                                     FOREIGN KEY (appointment_id) REFERENCES appointment(id)
);
CREATE TABLE IF NOT EXISTS users (
                                     id INT AUTO_INCREMENT PRIMARY KEY,
                                     username VARCHAR(50) NOT NULL UNIQUE,
    password_hash VARCHAR(64) NOT NULL,
    salt VARCHAR(100) NOT NULL,
    role VARCHAR(20) NOT NULL,
    ref_id INT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
    );
