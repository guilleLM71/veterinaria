CREATE DATABASE IF NOT EXISTS `vet_db` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE `vet_db`;

-- Roles
CREATE TABLE `roles` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `name` VARCHAR(50) NOT NULL UNIQUE,
    `description` VARCHAR(255),
    `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    `updated_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- Users
CREATE TABLE `users` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `username` VARCHAR(50) NOT NULL UNIQUE,
    `email` VARCHAR(100) NOT NULL UNIQUE,
    `password` VARCHAR(255) NOT NULL,
    `first_name` VARCHAR(100),
    `last_name` VARCHAR(100),
    `phone` VARCHAR(20),
    `sex` VARCHAR(10),
    `enabled` BOOLEAN DEFAULT TRUE,
    `account_non_expired` BOOLEAN DEFAULT TRUE,
    `account_non_locked` BOOLEAN DEFAULT TRUE,
    `credentials_non_expired` BOOLEAN DEFAULT TRUE,
    `role_id` BIGINT,
    `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    `updated_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `created_by` VARCHAR(50),
    `updated_by` VARCHAR(50),
    FOREIGN KEY (`role_id`) REFERENCES `roles`(`id`)
);

-- Permissions
CREATE TABLE `permissions` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `name` VARCHAR(100) NOT NULL UNIQUE,
    `description` VARCHAR(255),
    `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Role Permissions
CREATE TABLE `role_permissions` (
    `role_id` BIGINT NOT NULL,
    `permission_id` BIGINT NOT NULL,
    PRIMARY KEY (`role_id`, `permission_id`),
    FOREIGN KEY (`role_id`) REFERENCES `roles`(`id`),
    FOREIGN KEY (`permission_id`) REFERENCES `permissions`(`id`)
);

-- Species
CREATE TABLE `species` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `name` VARCHAR(100) NOT NULL,
    `description` VARCHAR(255)
);

-- Breeds
CREATE TABLE `breeds` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `name` VARCHAR(100) NOT NULL,
    `species_id` BIGINT,
    FOREIGN KEY (`species_id`) REFERENCES `species`(`id`)
);

-- Pets
CREATE TABLE `pets` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `name` VARCHAR(100) NOT NULL,
    `species_id` BIGINT,
    `breed_id` BIGINT,
    `birth_date` DATE,
    `weight` DECIMAL(10,2),
    `sex` VARCHAR(10),
    `sterilized` BOOLEAN DEFAULT FALSE,
    `photo_url` VARCHAR(500),
    `owner_id` BIGINT,
    `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    `updated_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (`species_id`) REFERENCES `species`(`id`),
    FOREIGN KEY (`breed_id`) REFERENCES `breeds`(`id`),
    FOREIGN KEY (`owner_id`) REFERENCES `users`(`id`)
);

-- Appointments
CREATE TABLE `appointments` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `pet_id` BIGINT,
    `veterinarian_id` BIGINT,
    `appointment_date` DATE,
    `appointment_time` TIME,
    `reason` VARCHAR(500),
    `status` ENUM('PENDING','CONFIRMED','CANCELLED','COMPLETED') DEFAULT 'PENDING',
    `notes` TEXT,
    `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    `updated_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (`pet_id`) REFERENCES `pets`(`id`),
    FOREIGN KEY (`veterinarian_id`) REFERENCES `users`(`id`)
);

-- Medical Records
CREATE TABLE `medical_records` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `pet_id` BIGINT,
    `veterinarian_id` BIGINT,
    `appointment_id` BIGINT,
    `diagnosis` TEXT,
    `treatment` TEXT,
    `observations` TEXT,
    `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (`pet_id`) REFERENCES `pets`(`id`),
    FOREIGN KEY (`veterinarian_id`) REFERENCES `users`(`id`),
    FOREIGN KEY (`appointment_id`) REFERENCES `appointments`(`id`)
);

-- Vaccines
CREATE TABLE `vaccines` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `pet_id` BIGINT,
    `name` VARCHAR(200),
    `application_date` DATE,
    `next_dose_date` DATE,
    `lot_number` VARCHAR(100),
    `veterinarian_id` BIGINT,
    `notes` TEXT,
    `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (`pet_id`) REFERENCES `pets`(`id`),
    FOREIGN KEY (`veterinarian_id`) REFERENCES `users`(`id`)
);

-- Treatments
CREATE TABLE `treatments` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `medical_record_id` BIGINT,
    `description` TEXT,
    `start_date` DATE,
    `end_date` DATE,
    `dosage` VARCHAR(100),
    `medication` VARCHAR(200),
    `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (`medical_record_id`) REFERENCES `medical_records`(`id`)
);

-- Prescriptions
CREATE TABLE `prescriptions` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `medical_record_id` BIGINT,
    `medication` VARCHAR(200),
    `dosage` VARCHAR(100),
    `frequency` VARCHAR(100),
    `duration` VARCHAR(100),
    `notes` TEXT,
    `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (`medical_record_id`) REFERENCES `medical_records`(`id`)
);

-- Hospitalizations
CREATE TABLE `hospitalizations` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `pet_id` BIGINT,
    `admission_date` DATETIME,
    `discharge_date` DATETIME,
    `reason` TEXT,
    `observations` TEXT,
    `veterinarian_id` BIGINT,
    `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (`pet_id`) REFERENCES `pets`(`id`),
    FOREIGN KEY (`veterinarian_id`) REFERENCES `users`(`id`)
);

-- Surgeries
CREATE TABLE `surgeries` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `pet_id` BIGINT,
    `surgery_date` DATETIME,
    `description` TEXT,
    `veterinarian_id` BIGINT,
    `notes` TEXT,
    `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (`pet_id`) REFERENCES `pets`(`id`),
    FOREIGN KEY (`veterinarian_id`) REFERENCES `users`(`id`)
);

-- Categories
CREATE TABLE `categories` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `name` VARCHAR(100) NOT NULL,
    `description` VARCHAR(255),
    `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    `updated_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- Suppliers
CREATE TABLE `suppliers` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `name` VARCHAR(200) NOT NULL,
    `contact_name` VARCHAR(100),
    `phone` VARCHAR(20),
    `email` VARCHAR(100),
    `address` VARCHAR(500),
    `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    `updated_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- Products
CREATE TABLE `products` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `name` VARCHAR(200) NOT NULL,
    `description` TEXT,
    `category_id` BIGINT,
    `supplier_id` BIGINT,
    `price` DECIMAL(10,2),
    `cost` DECIMAL(10,2),
    `stock` INT DEFAULT 0,
    `min_stock` INT DEFAULT 0,
    `unit` VARCHAR(50),
    `barcode` VARCHAR(100),
    `expiration_date` DATE,
    `lot_number` VARCHAR(100),
    `active` BOOLEAN DEFAULT TRUE,
    `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    `updated_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (`category_id`) REFERENCES `categories`(`id`),
    FOREIGN KEY (`supplier_id`) REFERENCES `suppliers`(`id`)
);

-- Inventory Movements
CREATE TABLE `inventory_movements` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `product_id` BIGINT,
    `type` ENUM('IN','OUT') NOT NULL,
    `quantity` INT NOT NULL,
    `reference_type` VARCHAR(100),
    `reference_id` BIGINT,
    `notes` TEXT,
    `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    `created_by` VARCHAR(50),
    FOREIGN KEY (`product_id`) REFERENCES `products`(`id`)
);

-- Purchases
CREATE TABLE `purchases` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `supplier_id` BIGINT,
    `total` DECIMAL(12,2),
    `status` ENUM('PENDING','COMPLETED','CANCELLED') DEFAULT 'PENDING',
    `invoice_number` VARCHAR(100),
    `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    `updated_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `created_by` VARCHAR(50),
    FOREIGN KEY (`supplier_id`) REFERENCES `suppliers`(`id`)
);

-- Purchase Details
CREATE TABLE `purchase_details` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `purchase_id` BIGINT,
    `product_id` BIGINT,
    `quantity` INT,
    `unit_price` DECIMAL(10,2),
    `subtotal` DECIMAL(12,2),
    FOREIGN KEY (`purchase_id`) REFERENCES `purchases`(`id`),
    FOREIGN KEY (`product_id`) REFERENCES `products`(`id`)
);

-- Invoices
CREATE TABLE `invoices` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `invoice_number` VARCHAR(50) NOT NULL,
    `client_id` BIGINT,
    `appointment_id` BIGINT,
    `subtotal` DECIMAL(12,2),
    `tax` DECIMAL(12,2),
    `total` DECIMAL(12,2),
    `status` ENUM('PENDING','PAID','CANCELLED','REFUNDED') DEFAULT 'PENDING',
    `payment_method` VARCHAR(50),
    `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    `updated_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `created_by` VARCHAR(50),
    FOREIGN KEY (`client_id`) REFERENCES `users`(`id`),
    FOREIGN KEY (`appointment_id`) REFERENCES `appointments`(`id`)
);

-- Invoice Details
CREATE TABLE `invoice_details` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `invoice_id` BIGINT,
    `product_id` BIGINT,
    `description` VARCHAR(500),
    `quantity` INT,
    `unit_price` DECIMAL(10,2),
    `subtotal` DECIMAL(12,2),
    FOREIGN KEY (`invoice_id`) REFERENCES `invoices`(`id`),
    FOREIGN KEY (`product_id`) REFERENCES `products`(`id`)
);

-- Payments
CREATE TABLE `payments` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `invoice_id` BIGINT,
    `amount` DECIMAL(12,2),
    `payment_method` ENUM('CASH','CARD','TRANSFER','OTHER'),
    `payment_date` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    `reference` VARCHAR(200),
    `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (`invoice_id`) REFERENCES `invoices`(`id`)
);

-- Cash Register
CREATE TABLE `cash_register` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `opening_date` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    `closing_date` TIMESTAMP NULL DEFAULT NULL,
    `initial_amount` DECIMAL(12,2),
    `final_amount` DECIMAL(12,2),
    `status` ENUM('OPEN','CLOSED') DEFAULT 'OPEN',
    `created_by` VARCHAR(50),
    `observations` TEXT
);

-- Audit Log
CREATE TABLE `audit_log` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `action` VARCHAR(100),
    `entity_type` VARCHAR(100),
    `entity_id` BIGINT,
    `details` TEXT,
    `created_by` VARCHAR(50),
    `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- =============================================================================
-- INITIAL DATA
-- =============================================================================

-- Roles
INSERT INTO `roles` (`name`, `description`) VALUES
('ADMIN', 'Administrador del sistema'),
('VETERINARIO', 'Veterinario'),
('RECEPCIONISTA', 'Recepcionista'),
('INVENTARIO', 'Encargado de inventario'),
('CLIENTE', 'Cliente dueño de mascotas');

-- Species
INSERT INTO `species` (`name`, `description`) VALUES
('Perro', 'Canino doméstico'),
('Gato', 'Felino doméstico'),
('Ave', 'Aves domésticas'),
('Roedor', 'Roedores domésticos'),
('Reptil', 'Reptiles domésticos'),
('Pez', 'Peces de acuario'),
('Conejo', 'Conejos domésticos'),
('Otro', 'Otras especies');

-- Breeds for Perro (species_id = 1)
INSERT INTO `breeds` (`name`, `species_id`) VALUES
('Labrador', 1),
('Pastor Alemán', 1),
('Bulldog', 1),
('Poodle', 1),
('Chihuahua', 1),
('Golden Retriever', 1),
('Otro', 1);

-- Breeds for Gato (species_id = 2)
INSERT INTO `breeds` (`name`, `species_id`) VALUES
('Persa', 2),
('Siamés', 2),
('Maine Coon', 2),
('Bengalí', 2),
('Otro', 2);

-- Admin user (password: admin123 -> BCrypt hash)
INSERT INTO `users` (`username`, `email`, `password`, `first_name`, `last_name`, `enabled`, `role_id`)
VALUES (
    'admin',
    'admin@vet.com',
    '$2b$10$Xz2/Sfo1TWygd7Zo.h7cE.0PX5VPJPHSKH1/DjHyfyhZ9y5rmpW/2',
    'Admin',
    'Sistema',
    TRUE,
    (SELECT `id` FROM `roles` WHERE `name` = 'ADMIN')
);
