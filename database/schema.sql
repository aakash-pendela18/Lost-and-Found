CREATE DATABASE IF NOT EXISTS vitap_lost_found CHARACTER SET utf8mb4;
USE vitap_lost_found;

CREATE TABLE IF NOT EXISTS admins (
    email VARCHAR(254) PRIMARY KEY,
    salt BINARY(16) NOT NULL,
    password_hash BINARY(32) NOT NULL,
    enabled BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE IF NOT EXISTS sample_items (
    id INT PRIMARY KEY,
    title VARCHAR(70) NOT NULL,
    kind ENUM('Lost','Found') NOT NULL,
    location VARCHAR(60) NOT NULL,
    image VARCHAR(20) NOT NULL,
    description VARCHAR(220) NOT NULL,
    reported_on DATE NOT NULL
);

INSERT INTO sample_items (id,title,kind,location,image,description,reported_on) VALUES
(1, 'Blue backpack', 'Lost', 'AB1', 'bag', 'Navy blue bag with a tan patch, last seen near the ground floor classrooms.', '2027-01-06'),
(2, 'Yellow headphones', 'Found', 'Central Library', 'audio', 'Over-ear headphones found near the reading tables.', '2027-01-06'),
(3, 'Scientific calculator', 'Found', 'AB2', 'calc', 'A dark scientific calculator left behind after a class.', '2027-01-05'),
(4, 'Green water bottle', 'Lost', 'Food Court', 'bottle', 'Green steel bottle with a dark cap, last seen near the seating area.', '2027-01-05'),
(5, 'Brown notebook', 'Lost', 'Central Block', 'note', 'Brown hardbound notebook with a cream label on the cover.', '2027-01-05'),
(6, 'Steel bottle', 'Found', 'Sports Complex', 'bottle', 'A reusable steel bottle found near the courts.', '2027-01-05')
ON DUPLICATE KEY UPDATE id = sample_items.id;
