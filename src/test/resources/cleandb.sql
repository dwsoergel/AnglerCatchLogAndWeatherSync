# -- Drop tables in reverse order of foreign key dependencies to avoid constraint errors
# DROP TABLE IF EXISTS tackle_items;
# DROP TABLE IF EXISTS catch_logs;
# DROP TABLE IF EXISTS users;
#
# -- Recreate tables
# CREATE TABLE users (
#                        id INT AUTO_INCREMENT PRIMARY KEY,
#                        username VARCHAR(255) NOT NULL UNIQUE,
#                        email VARCHAR(255) NOT NULL
# );
#
# CREATE TABLE catch_logs (
#                             id INT AUTO_INCREMENT PRIMARY KEY,
#                             species VARCHAR(255),
#                             weight DOUBLE,
#                             user_id INT,
#                             FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
# );
#
# CREATE TABLE tackle_items (
#                               id INT AUTO_INCREMENT PRIMARY KEY,
#                               item_name VARCHAR(255),
#                               lure_type VARCHAR(255),
#                               user_id INT,
#                               FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
# );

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
                            barometric_pressure VARCHAR(100),
                            wind_speed_dir VARCHAR(100),
                            humidity_sky VARCHAR(100),
                            FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);