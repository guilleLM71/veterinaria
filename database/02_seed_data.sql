USE `vet_db`;

-- Demo users (password: admin123)
INSERT IGNORE INTO `users` (`username`, `email`, `password`, `first_name`, `last_name`, `phone`, `enabled`, `role_id`) VALUES
('drperez', 'perez@vetsystem.com', '$2b$10$Xz2/Sfo1TWygd7Zo.h7cE.0PX5VPJPHSKH1/DjHyfyhZ9y5rmpW/2', 'Carlos', 'Pérez', '555-0002', TRUE, (SELECT id FROM roles WHERE name = 'VETERINARIO')),
('dralopez', 'lopez@vetsystem.com', '$2b$10$Xz2/Sfo1TWygd7Zo.h7cE.0PX5VPJPHSKH1/DjHyfyhZ9y5rmpW/2', 'Ana', 'López', '555-0003', TRUE, (SELECT id FROM roles WHERE name = 'VETERINARIO')),
('recepcionista', 'recep@vetsystem.com', '$2b$10$Xz2/Sfo1TWygd7Zo.h7cE.0PX5VPJPHSKH1/DjHyfyhZ9y5rmpW/2', 'María', 'González', '555-0004', TRUE, (SELECT id FROM roles WHERE name = 'RECEPCIONISTA')),
('inventario', 'inv@vetsystem.com', '$2b$10$Xz2/Sfo1TWygd7Zo.h7cE.0PX5VPJPHSKH1/DjHyfyhZ9y5rmpW/2', 'Roberto', 'García', '555-0005', FALSE, (SELECT id FROM roles WHERE name = 'INVENTARIO')),
('maria.gonzalez', 'maria@cliente.com', '$2b$10$Xz2/Sfo1TWygd7Zo.h7cE.0PX5VPJPHSKH1/DjHyfyhZ9y5rmpW/2', 'María', 'González', '555-1001', TRUE, (SELECT id FROM roles WHERE name = 'CLIENTE')),
('juan.perez', 'juan@cliente.com', '$2b$10$Xz2/Sfo1TWygd7Zo.h7cE.0PX5VPJPHSKH1/DjHyfyhZ9y5rmpW/2', 'Juan', 'Pérez', '555-1002', TRUE, (SELECT id FROM roles WHERE name = 'CLIENTE')),
('ana.lopez', 'ana@cliente.com', '$2b$10$Xz2/Sfo1TWygd7Zo.h7cE.0PX5VPJPHSKH1/DjHyfyhZ9y5rmpW/2', 'Ana', 'López', '555-1003', TRUE, (SELECT id FROM roles WHERE name = 'CLIENTE')),
('carlos.rodriguez', 'carlos@cliente.com', '$2b$10$Xz2/Sfo1TWygd7Zo.h7cE.0PX5VPJPHSKH1/DjHyfyhZ9y5rmpW/2', 'Carlos', 'Rodríguez', '555-1004', TRUE, (SELECT id FROM roles WHERE name = 'CLIENTE'));

-- Categories & suppliers
INSERT IGNORE INTO `categories` (`name`, `description`) VALUES
('Medicamentos', 'Medicamentos veterinarios'),
('Alimentos', 'Alimentos para mascotas'),
('Higiene', 'Productos de higiene');

INSERT IGNORE INTO `suppliers` (`name`, `contact_name`, `phone`, `email`) VALUES
('Vet Pharma', 'Contacto Vet', '555-2001', 'ventas@vetpharma.com'),
('Pet Food Inc.', 'Ventas Pet', '555-2002', 'ventas@petfood.com'),
('Grooming Pro', 'Grooming', '555-2003', 'info@grooming.com');
