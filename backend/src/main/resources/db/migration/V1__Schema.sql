-- 1. Tabla: persons (Entidad base para datos demográficos)
-- Dependencias: Ninguna
CREATE TABLE IF NOT EXISTS persons (
    id INT AUTO_INCREMENT PRIMARY KEY,
    document_number VARCHAR(50) NOT NULL,
    document_type VARCHAR(20) NOT NULL,
    names VARCHAR(100),
    surnames VARCHAR(100),
    gender VARCHAR(20),
    phone VARCHAR(20),
    active BOOLEAN DEFAULT TRUE,
    -- Restricción única lógica (opcional pero recomendada)
    CONSTRAINT uq_person_document UNIQUE (document_type, document_number)
);

-- 2. Tabla: users
-- Dependencias: persons
CREATE TABLE IF NOT EXISTS users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    uuid UUID NOT NULL UNIQUE, -- UUID suele mapearse a CHAR(36) o BINARY(16)
    id_person INT NOT NULL UNIQUE,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    email VARCHAR(100),
    verified BOOLEAN DEFAULT FALSE,
    privilege INT,
    active BOOLEAN DEFAULT TRUE,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    CONSTRAINT fk_users_person FOREIGN KEY (id_person) REFERENCES persons(id)
);

-- 3. Tabla: patients (Nota: Respetando el @Table(name="patients") de tu código)
-- Dependencias: persons
CREATE TABLE IF NOT EXISTS patients (
    id INT AUTO_INCREMENT PRIMARY KEY,
    id_person INT NOT NULL UNIQUE,
    history VARCHAR(20) NOT NULL UNIQUE,
    type_blood VARCHAR(5),
    active BOOLEAN DEFAULT TRUE,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    CONSTRAINT fk_patients_person FOREIGN KEY (id_person) REFERENCES persons(id)
);

-- 4. Tabla: doctors
-- Dependencias: persons
CREATE TABLE IF NOT EXISTS doctors (
    id INT AUTO_INCREMENT PRIMARY KEY,
    id_person INT NOT NULL UNIQUE,
    specialty VARCHAR(100) NOT NULL,
    active BOOLEAN DEFAULT TRUE,
    
    CONSTRAINT fk_doctors_person FOREIGN KEY (id_person) REFERENCES persons(id)
);

-- 5. Tabla: doctors_schedules
-- Dependencias: doctors
CREATE TABLE IF NOT EXISTS doctors_schedules (
    id INT AUTO_INCREMENT PRIMARY KEY,
    doctor_id INT NOT NULL,
    day TINYINT, -- Mapeo de DayOfWeek (0-6 o 1-7 según configuración JPA, usualmente ordinal)
    start_time TIME NOT NULL,
    end_time TIME NOT NULL,
    active BOOLEAN DEFAULT TRUE,
    
    CONSTRAINT fk_schedules_doctor FOREIGN KEY (doctor_id) REFERENCES doctors(id)
);

-- 6. Tabla: appointments
-- Dependencias: doctors, persons
CREATE TABLE IF NOT EXISTS appointments (
    id INT AUTO_INCREMENT PRIMARY KEY,
    day DATE,      -- LocalDate
    hour TIME,     -- LocalTime
    doctor_id INT NOT NULL,
    patient_id INT NOT NULL, -- Apunta a persons, no a patients, según tu código
    active BOOLEAN DEFAULT TRUE,
    
    CONSTRAINT fk_appointments_doctor FOREIGN KEY (doctor_id) REFERENCES doctors(id),
    CONSTRAINT fk_appointments_patient FOREIGN KEY (patient_id) REFERENCES patients(id)
);