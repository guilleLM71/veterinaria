CREATE TABLE IF NOT EXISTS pets (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    species_id BIGINT,
    breed_id BIGINT,
    birth_date DATE,
    weight DOUBLE,
    sex VARCHAR(10),
    sterilized BOOLEAN DEFAULT FALSE,
    photo_url VARCHAR(500),
    owner_id BIGINT NOT NULL,
    created_at DATETIME,
    updated_at DATETIME
);

CREATE TABLE IF NOT EXISTS appointments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    pet_id BIGINT NOT NULL,
    veterinarian_id BIGINT NOT NULL,
    appointment_date DATE NOT NULL,
    appointment_time TIME NOT NULL,
    reason VARCHAR(500) NOT NULL,
    status VARCHAR(20) DEFAULT 'PENDING',
    notes VARCHAR(1000),
    created_at DATETIME,
    updated_at DATETIME
);

CREATE TABLE IF NOT EXISTS medical_records (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    pet_id BIGINT NOT NULL,
    veterinarian_id BIGINT NOT NULL,
    appointment_id BIGINT,
    diagnosis VARCHAR(2000) NOT NULL,
    treatment VARCHAR(2000),
    observations VARCHAR(2000),
    created_at DATETIME
);

CREATE TABLE IF NOT EXISTS vaccines (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    pet_id BIGINT NOT NULL,
    name VARCHAR(100) NOT NULL,
    application_date DATE NOT NULL,
    next_dose_date DATE,
    lot_number VARCHAR(50),
    veterinarian_id BIGINT,
    notes VARCHAR(500),
    created_at DATETIME
);
