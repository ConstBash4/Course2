DROP ALL OBJECTS;
CREATE TABLE roles (
    id   BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(50) NOT NULL UNIQUE
);

CREATE TABLE users (
    id          BIGINT PRIMARY KEY AUTO_INCREMENT,
    username    VARCHAR(50) NOT NULL UNIQUE,
    password    VARCHAR(255) NOT NULL,
    enabled     BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE user_roles (
    user_id BIGINT NOT NULL,
    role_id BIGINT NOT NULL,
    PRIMARY KEY (user_id, role_id),
    CONSTRAINT fk_user_roles_user
        FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_user_roles_role
        FOREIGN KEY (role_id) REFERENCES roles(id) ON DELETE CASCADE
);

CREATE TABLE vehicles (
    vehicle_id       BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id          BIGINT NOT NULL,
    model            VARCHAR(50) NOT NULL,
    capacity_tons    DECIMAL(4,1) NOT NULL,
    fuel_efficiency  DECIMAL(5,2) NOT NULL,

    CONSTRAINT fk_vehicle_user
        FOREIGN KEY (user_id) REFERENCES users(id)
        ON DELETE CASCADE
        ON UPDATE CASCADE
);

CREATE TABLE trips (
    trip_id     BIGINT AUTO_INCREMENT PRIMARY KEY,
    vehicle_id  BIGINT NOT NULL,
    trip_date   DATE NOT NULL,
    distance_km DECIMAL(7,2) NOT NULL,
    fuel_used_l DECIMAL(6,2) NULL,
    CONSTRAINT fk_trip_vehicle
        FOREIGN KEY (vehicle_id) REFERENCES vehicles(vehicle_id)
        ON DELETE CASCADE
        ON UPDATE NO ACTION
);

