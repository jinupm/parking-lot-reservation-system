-- Floors table remains the same
CREATE TABLE floors (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL UNIQUE
);

-- Vehicle types table
CREATE TABLE vehicle_types (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50),
    rate_per_hour FLOAT
);


-- Slots table now references vehicle_types
CREATE TABLE slots (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    slot_number VARCHAR(50) NOT NULL,
    floor_id BIGINT,
    vehicle_type_id BIGINT NOT NULL,
    CONSTRAINT fk_floor FOREIGN KEY (floor_id) REFERENCES floors(id),
    CONSTRAINT fk_vehicle_type FOREIGN KEY (vehicle_type_id) REFERENCES vehicle_types(id)
);

-- Reservations table
CREATE TABLE reservations (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    vehicle_number VARCHAR(50) NOT NULL,
    start_time TIMESTAMP,
    end_time TIMESTAMP,
    total_cost FLOAT,
    slot_id BIGINT,
    version BIGINT,
    CONSTRAINT fk_slot FOREIGN KEY (slot_id) REFERENCES slots(id)
);
