-- Drop tables in reverse order of foreign key dependencies to avoid constraint errors
DROP TABLE IF EXISTS tackle_items;
DROP TABLE IF EXISTS catch_logs;
DROP TABLE IF EXISTS users;

-- Recreate tables
CREATE TABLE users (
                       id INT AUTO_INCREMENT PRIMARY KEY,
                       cognito_sub VARCHAR(255) UNIQUE,
                       username VARCHAR(255) NOT NULL UNIQUE,
                       email VARCHAR(255) NOT NULL
);

CREATE TABLE tackle_items (
                              id INT AUTO_INCREMENT PRIMARY KEY,
                              item_name VARCHAR(255) NOT NULL,
                              lure_type VARCHAR(255),
                              user_id INT NOT NULL,
                              FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE TABLE catch_logs (
                            id INT AUTO_INCREMENT PRIMARY KEY,
                            user_id INT NOT NULL,
                            species VARCHAR(255) NOT NULL,
                            weight DOUBLE,
                            length_in DOUBLE,
                            lure_used VARCHAR(255),
                            latitude DOUBLE,
                            longitude DOUBLE,
                            caught_at DATETIME,
                            notes TEXT,
                            temperature_f DOUBLE,
                            pressure_in_hg DOUBLE,
                            wind_speed_mph INT,
                            wind_direction VARCHAR(20),
                            humidity_percent INT,
                            weather_condition VARCHAR(100),
                            FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- Seed test data
INSERT INTO users (id, cognito_sub, username, email) VALUES
                                                         (1, 'sub-test-1', 'angler1', 'angler1@example.com'),
                                                         (2, 'sub-test-2', 'angler2', 'angler2@example.com');

INSERT INTO tackle_items (id, item_name, lure_type, user_id) VALUES
    (1, 'Wacky Worm', 'Soft Plastic', 1);

INSERT INTO catch_logs (
    id, user_id, species, weight, length_in, lure_used,
    temperature_f, pressure_in_hg, wind_speed_mph, wind_direction, humidity_percent, weather_condition
) VALUES (
             1, 1, 'Largemouth Bass', 3.5, 18.0, 'Wacky Worm',
             68.5, 29.92, 12, 'NW', 55, 'Partly Cloudy'
         );