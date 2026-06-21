-- Demo accounts: admin@example.com, manager@example.com, user@example.com
-- Every demo account uses the password: Password123!
INSERT INTO users (first_name, last_name, email, password_hash, phone_number, is_blocked, role_id)
VALUES
    ('Aida', 'Admin', 'admin@example.com',
     'a109e36947ad56de1dca1cc49f0ef8ac9ad9a7b1aa0df41fb3c4cb73c1ff01ea',
     '+77000001001', FALSE, (SELECT id FROM roles WHERE name = 'ADMIN')),
    ('Maksat', 'Manager', 'manager@example.com',
     'a109e36947ad56de1dca1cc49f0ef8ac9ad9a7b1aa0df41fb3c4cb73c1ff01ea',
     '+77000001002', FALSE, (SELECT id FROM roles WHERE name = 'MANAGER')),
    ('Aruzhan', 'User', 'user@example.com',
     'a109e36947ad56de1dca1cc49f0ef8ac9ad9a7b1aa0df41fb3c4cb73c1ff01ea',
     '+77000001003', FALSE, (SELECT id FROM roles WHERE name = 'USER'));

INSERT INTO locations (country, city)
VALUES
    ('Kazakhstan', 'Almaty'),
    ('Kazakhstan', 'Astana'),
    ('Kyrgyzstan', 'Bishkek');

INSERT INTO tours (title, description, price, duration_days, available_seats, location_id, status_id)
VALUES
    ('Almaty Mountain Escape', 'A guided hiking tour through the mountains near Almaty.', 899.99, 4, 12,
     (SELECT id FROM locations WHERE country = 'Kazakhstan' AND city = 'Almaty'),
     (SELECT id FROM tour_statuses WHERE name = 'APPROVED')),
    ('Astana City Weekend', 'A weekend tour of Astana architecture, museums, and local food.', 499.99, 2, 20,
     (SELECT id FROM locations WHERE country = 'Kazakhstan' AND city = 'Astana'),
     (SELECT id FROM tour_statuses WHERE name = 'PENDING')),
    ('Bishkek Culture Tour', 'A cultural trip featuring Bishkek landmarks and traditional cuisine.', 649.99, 3, 15,
     (SELECT id FROM locations WHERE country = 'Kyrgyzstan' AND city = 'Bishkek'),
     (SELECT id FROM tour_statuses WHERE name = 'REJECTED'));
