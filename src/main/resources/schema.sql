CREATE TABLE IF NOT EXISTS vehicles (
    vin              VARCHAR(32)    PRIMARY KEY,
    vehicle_type     VARCHAR(16)    NOT NULL CHECK (vehicle_type IN ('Car', 'Truck')),
    brand            VARCHAR(100)   NOT NULL,
    model            VARCHAR(100)   NOT NULL,
    manufacture_year INT            NOT NULL CHECK (manufacture_year >= 1886 AND manufacture_year <= 2100),
    price            NUMERIC(12, 2) NOT NULL CHECK (price >= 0),
    engine_type      VARCHAR(20)    NOT NULL CHECK (engine_type IN ('DIESEL', 'GASOLINE', 'ELECTRIC', 'UNKNOWN')),
    horsepower       INT            NOT NULL CHECK (horsepower > 0),
    seating_capacity INT            NOT NULL DEFAULT 0 CHECK (seating_capacity >= 0),
    is_electric      BOOLEAN        NOT NULL DEFAULT FALSE,
    payload_capacity NUMERIC(10, 2) NOT NULL DEFAULT 0 CHECK (payload_capacity >= 0),
    gps_model        VARCHAR(100)
);

CREATE TABLE IF NOT EXISTS equipment (
    id          BIGSERIAL    PRIMARY KEY,
    name        VARCHAR(100) NOT NULL UNIQUE,
    description VARCHAR(255) NOT NULL DEFAULT ''
);

CREATE TABLE IF NOT EXISTS vehicle_equipment (
    vehicle_vin  VARCHAR(32) NOT NULL REFERENCES vehicles(vin) ON DELETE CASCADE,
    equipment_id BIGINT      NOT NULL REFERENCES equipment(id) ON DELETE CASCADE,
    PRIMARY KEY (vehicle_vin, equipment_id)
);

CREATE TABLE IF NOT EXISTS maintenance_requests (
    id                 BIGSERIAL      PRIMARY KEY,
    request_code       VARCHAR(32)    NOT NULL UNIQUE,
    vehicle_vin        VARCHAR(32)    NOT NULL REFERENCES vehicles(vin) ON DELETE CASCADE,
    client_name        VARCHAR(100)   NOT NULL,
    issue_description  TEXT           NOT NULL,
    status             VARCHAR(16)    NOT NULL DEFAULT 'PENDING' CHECK (status IN ('PENDING', 'COMPLETED')),
    mechanic_name      VARCHAR(100),
    maintenance_cost   NUMERIC(10, 2),
    maintenance_notes  TEXT,
    created_at         TIMESTAMP      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    completed_at       TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_requests_vehicle_vin ON maintenance_requests(vehicle_vin);
CREATE INDEX IF NOT EXISTS idx_requests_status_created ON maintenance_requests(status, created_at);

CREATE TABLE IF NOT EXISTS user_accounts (
    username      VARCHAR(40) PRIMARY KEY,
    password_hash VARCHAR(255) NOT NULL,
    role          VARCHAR(10) NOT NULL CHECK (role IN ('USER', 'ADMIN')),
    created_at    TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
