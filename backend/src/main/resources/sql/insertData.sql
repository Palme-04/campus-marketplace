DELETE FROM report;
DELETE FROM payment;
DELETE FROM message;
DELETE FROM chat;
DELETE FROM article_image;
DELETE FROM wishlist_map;
DELETE FROM blocklist_map;
DELETE FROM article;
DELETE FROM violations_map;
DELETE FROM password_reset_token;
DELETE FROM app_user;

INSERT INTO app_user (id, username, email, password, role, status)
VALUES (-1, 'testuser2', 'test2@example.com', '$2a$10$lp2fQITTI2MafSb2t9F3BuH2D2xfqRsRPamkanSIgsh9QVnH7Bqpu', 'ROLE_USER', 'ACTIVE');

INSERT INTO app_user (id, username, email, password, role, status)
VALUES (-2, 'testuser3', 'test3@example.com', '$2a$10$lp2fQITTI2MafSb2t9F3BuH2D2xfqRsRPamkanSIgsh9QVnH7Bqpu', 'ROLE_ADMIN', 'ACTIVE');

INSERT INTO app_user (id, username, email, password, role, status) VALUES
(-3, 'admin', 'admin@email.com', '$2a$10$IYAh2MzDC6gYIEDwHuUhY.wLtHaeJHiIWQPPcG1CrxRJDRHEbr8se', 'ROLE_ADMIN',  'ACTIVE'),
(-4, 'alice', 'alice@example.com', '$2a$10$lp2fQITTI2MafSb2t9F3BuH2D2xfqRsRPamkanSIgsh9QVnH7Bqpu', 'ROLE_USER',  'ACTIVE'),
(-5, 'carol', 'carol@example.com', '$2a$10$lp2fQITTI2MafSb2t9F3BuH2D2xfqRsRPamkanSIgsh9QVnH7Bqpu', 'ROLE_USER',  'ACTIVE'),
(-6, 'dan',   'dan@example.com', '$2a$10$lp2fQITTI2MafSb2t9F3BuH2D2xfqRsRPamkanSIgsh9QVnH7Bqpu', 'ROLE_USER',  'ACTIVE'),
(-7, 'erin',  'erin@example.com', '$2a$10$lp2fQITTI2MafSb2t9F3BuH2D2xfqRsRPamkanSIgsh9QVnH7Bqpu', 'ROLE_USER',  'ACTIVE');

INSERT INTO app_user (id, username, email, password, role, status)
VALUES (-8, 'testuser1', 'test1@example.com', '$2a$10$lp2fQITTI2MafSb2t9F3BuH2D2xfqRsRPamkanSIgsh9QVnH7Bqpu', 'ROLE_USER', 'ACTIVE');

INSERT INTO article (id, title, description, price, created_at, status, category, seller_id)
VALUES ( -1,'Gaming Laptop', 'High-end gaming laptop with RTX 3080', 1799.99, '2025-05-10 12:00:00', 'AVAILABLE', 'LectureScriptCopies', -8);

INSERT INTO article (id, title, description, price, created_at, status, category, seller_id)
VALUES       (-2,'Vintage Chair', 'Comfortable and stylish chair from the 70s', 149.99, '2025-05-11 09:30:00', 'AVAILABLE', 'LectureScriptCopies', -8);

INSERT INTO article (id, title, description, price, created_at, status, category, seller_id)
VALUES      ( -3,'Mountain Bike', 'Durable bike for off-road trails', 899.00, '2025-05-08 16:45:00', 'SOLD', 'LectureScriptCopies', -8);

INSERT INTO article (id, title, description, price, created_at, status, category, seller_id)
VALUES     ( -4,'Cookbook Collection', 'Set of 5 vegan cookbooks', 59.99, '2025-05-12 14:20:00', 'AVAILABLE', 'LectureScriptCopies', -8);

INSERT INTO article (id, title, description, price, created_at, status, category, seller_id)
VALUES      ( -5,'Smartphone', 'Almost new Pixel 7, no scratches', 499.50, '2025-05-09 11:15:00', 'AVAILABLE', 'LectureScriptCopies', -8);

INSERT INTO article (id, title, description, price, created_at, status, category, seller_id)
VALUES      ( -6,'Desk Lamp', 'new LED lamp with adjustable brightness', 29.99, '2025-05-07 19:00:00', 'AVAILABLE', 'LectureScriptCopies', -8);

INSERT INTO article (id, title, description, price, created_at, status, category, seller_id)
VALUES      ( -7,'Running Shoes', 'Nike Air Zoom, size 42', 79.90, '2025-05-10 08:10:00', 'SOLD', 'AlgebraBooks', -8);

INSERT INTO article (id, title, description, price, created_at, status, category, seller_id)
VALUES      ( -8,'Guitar', 'Acoustic guitar, perfect for beginners', 199.99, '2025-05-13 17:50:00', 'AVAILABLE', 'AlgebraBooks', -8);

INSERT INTO article (id, title, description, price, created_at, status, category, seller_id)
VALUES      ( -9,'Monitor', '27-inch 4K display, great condition', 299.00, '2025-05-14 10:40:00', 'AVAILABLE', 'AlgebraBooks', -8);

INSERT INTO article (id, title, description, price, created_at, status, category, seller_id)
VALUES       ( -10,'Yoga Mat', 'Non-slip and eco-friendly material', 25.00, '2025-05-12 13:05:00', 'AVAILABLE', 'AlgebraBooks', -8);

INSERT INTO report (reported_id, reporter_id, report_message, status, violation_1, violation_2, violation_3, violation_4)
VALUES
(-8, -4, 'Spam',      'PENDING', TRUE, FALSE,TRUE,FALSE),
(-8, -5, 'Spam',      'PENDING', FALSE, FALSE,TRUE,FALSE),
(-8, -6, 'Spam',      'PENDING', TRUE, TRUE,FALSE,FALSE),
(-8, -7, 'Offensive', 'PENDING', FALSE, TRUE,FALSE,TRUE),
(-4, -5, 'Harassment','PENDING', FALSE, FALSE,TRUE,TRUE),
(-4, -6, 'Harassment','PENDING', TRUE, FALSE,TRUE,FALSE);
