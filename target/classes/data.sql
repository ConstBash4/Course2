INSERT INTO roles (name) VALUES ('ADMIN'), ('USER'), ('READ_ONLY');

INSERT INTO users (username, password, enabled)
VALUES ('admin', '$2a$10$UI6a1u7LthlVWgQ/pIJNOOQOloY5ZwAA2EkQcQjqgWbW.ha.uZzhy', TRUE),
       ('user',  '$2a$10$HfGvYgR9pS3YkQz6JqT4eKz5B1q3M2lO5x7v6Z7x6J5r1eD8sKcVw', TRUE);

INSERT INTO user_roles (user_id, role_id)
SELECT u.id, r.id
FROM   users  u
JOIN   roles  r
ON     r.name = 'ADMIN'
WHERE  u.username = 'admin';

INSERT INTO user_roles (user_id, role_id)
SELECT u.id, r.id
FROM   users  u
JOIN   roles  r
      ON r.name = 'USER'
WHERE  u.username = 'user';

INSERT INTO vehicles (model, capacity_tons, fuel_efficiency, user_id)
VALUES
    ('Volvo FH16',      22.5, 25.30, 1),
    ('Mercedes Actros', 18.7, 24.10, 1),

    ('DAF XF',          15.0, 26.50, 2),
    ('Scania R500',     16.2, 23.75, 2);

INSERT INTO trips (vehicle_id, trip_date, distance_km, fuel_used_l)
VALUES
    (1, '2024-01-04', 300.00,  75.90),
    (1, '2024-02-12', 250.00,  63.25),

    (2, '2024-01-07', 350.00,  84.28),
    (2, '2024-02-14', 280.00,  67.48),

    (3, '2024-01-09', 200.00,  50.10),
    (3, '2024-02-20', 180.00,  45.15),

    (4, '2024-03-01', 220.00,  55.50),
    (4, '2024-04-10', 190.00,  47.80);