-- Insert sample vehicle types
INSERT INTO vehicle_types (name, rate_per_hour) VALUES
('FOUR_WHEELER', 30.0),
('TWO_WHEELER', 20.0);


-- Insert sample floors
INSERT INTO floors (name) VALUES
('Ground Floor'),
('First Floor');

-- Insert sample slots (vehicle_type_id references vehicle_types.id)
INSERT INTO slots (slot_number, vehicle_type_id, floor_id) VALUES
('G1', 2, 1), -- FOUR_WHEELER
('G2', 1, 1), -- TWO_WHEELER
('F1', 2, 2), -- FOUR_WHEELER
('F2', 1, 2); -- TWO_WHEELER

-- Insert sample reservations (slot_id references slots.id)
INSERT INTO reservations (vehicle_number, start_time, end_time, total_cost, slot_id, version)
VALUES
('KL07AB1234', '2025-08-16 10:00:00', '2025-08-16 12:00:00', 60.00, 1, 0);
