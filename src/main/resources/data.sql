INSERT INTO vehicles (vin, vehicle_type, brand, model, manufacture_year, price, engine_type, horsepower, seating_capacity, is_electric, payload_capacity, gps_model)
VALUES
    ('VIN-1',  'Car',   'Tesla',   'Model 3', 2024,  42000.00, 'ELECTRIC', 346, 5, TRUE,  0.00, 'Tesla Nav Pro'),
    ('VIN-2',  'Truck', 'Volvo',   'FH16',    2022, 120000.00, 'DIESEL',   750, 0, FALSE, 25.00, 'Garmin Dezl OTR'),
    ('VIN-3',  'Car',   'Toyota',  'Camry',   2020,  24500.00, 'GASOLINE', 203, 5, FALSE,  0.00, 'Toyota Touch 2'),
    ('VIN-4',  'Truck', 'Scania',  'R500',    2023, 135000.00, 'DIESEL',   500, 0, FALSE, 20.50, 'Garmin Dezl 780'),
    ('VIN-5',  'Car',   'Honda',   'CR-V',    2021,  28900.00, 'GASOLINE', 190, 5, FALSE,  0.00, NULL),
    ('VIN-6',  'Car',   'Hyundai', 'Ioniq 5', 2025,  46500.00, 'ELECTRIC', 320, 5, TRUE,  0.00, 'Hyundai Live Nav')
ON CONFLICT (vin) DO NOTHING;

INSERT INTO equipment (name, description)
VALUES
    ('GPS Navigator',    'Встроенная спутниковая навигация'),
    ('ABS System',       'Антиблокировочная система тормозов'),
    ('Climate Control',  'Двухзонный климат-контроль'),
    ('Heated Seats',     'Подогрев сидений'),
    ('Hydraulic Lift',   'Гидравлический подъёмник для грузовых платформ'),
    ('Adaptive Cruise',  'Адаптивный круиз-контроль')
ON CONFLICT (name) DO NOTHING;

INSERT INTO vehicle_equipment (vehicle_vin, equipment_id)
SELECT v.vin, e.id
FROM (VALUES
    ('VIN-1', 'GPS Navigator'),
    ('VIN-1', 'ABS System'),
    ('VIN-1', 'Climate Control'),
    ('VIN-1', 'Adaptive Cruise'),
    ('VIN-2', 'GPS Navigator'),
    ('VIN-2', 'ABS System'),
    ('VIN-2', 'Hydraulic Lift'),
    ('VIN-3', 'GPS Navigator'),
    ('VIN-3', 'Climate Control'),
    ('VIN-3', 'Heated Seats'),
    ('VIN-4', 'GPS Navigator'),
    ('VIN-4', 'ABS System'),
    ('VIN-4', 'Hydraulic Lift'),
    ('VIN-5', 'ABS System'),
    ('VIN-5', 'Heated Seats'),
    ('VIN-6', 'GPS Navigator'),
    ('VIN-6', 'Adaptive Cruise'),
    ('VIN-6', 'Climate Control')
) AS v(vin, eq_name)
JOIN equipment e ON e.name = v.eq_name
WHERE EXISTS (SELECT 1 FROM vehicles vh WHERE vh.vin = v.vin)
ON CONFLICT DO NOTHING;

INSERT INTO maintenance_requests (request_code, vehicle_vin, client_name, issue_description, status, mechanic_name, maintenance_cost, maintenance_notes, created_at, completed_at)
VALUES
    ('REQ-1001', 'VIN-2', 'Иван Петров',    'Плановая проверка гидравлики и масла', 'PENDING',   NULL,      NULL,   NULL,                                                                NOW() - INTERVAL '3 hours', NULL),
    ('REQ-1002', 'VIN-3', 'Анна Смирнова',  'Скрип тормозных колодок при торможении', 'PENDING', NULL,      NULL,   NULL,                                                                NOW() - INTERVAL '1 hour',  NULL),
    ('REQ-1003', 'VIN-1', 'Дмитрий Волков', 'Проверка батареи перед дальней поездкой', 'COMPLETED', 'Алексей', 150.00, 'Car maintenance: Checking brakes, tire pressure and battery.',      NOW() - INTERVAL '2 days',  NOW() - INTERVAL '1 day')
ON CONFLICT (request_code) DO NOTHING;
