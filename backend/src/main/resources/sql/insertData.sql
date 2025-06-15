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

-- Nutzer
INSERT INTO app_user (id, username, email, password, role, status)
VALUES
    (-1, 'testuser2', 'test2@example.com', '$2a$10$lp2fQITTI2MafSb2t9F3BuH2D2xfqRsRPamkanSIgsh9QVnH7Bqpu', 'ROLE_USER', 'ACTIVE'),
    (-2, 'testuser3', 'test3@example.com', '$2a$10$lp2fQITTI2MafSb2t9F3BuH2D2xfqRsRPamkanSIgsh9QVnH7Bqpu', 'ROLE_ADMIN', 'ACTIVE'),
    (-3, 'admin', 'admin@email.com', '$2a$10$IYAh2MzDC6gYIEDwHuUhY.wLtHaeJHiIWQPPcG1CrxRJDRHEbr8se', 'ROLE_ADMIN', 'ACTIVE'),
    (-4, 'alice', 'alice@example.com', '$2a$10$lp2fQITTI2MafSb2t9F3BuH2D2xfqRsRPamkanSIgsh9QVnH7Bqpu', 'ROLE_USER', 'ACTIVE'),
    (-5, 'carol', 'carol@example.com', '$2a$10$lp2fQITTI2MafSb2t9F3BuH2D2xfqRsRPamkanSIgsh9QVnH7Bqpu', 'ROLE_USER', 'ACTIVE'),
    (-6, 'dan', 'dan@example.com', '$2a$10$lp2fQITTI2MafSb2t9F3BuH2D2xfqRsRPamkanSIgsh9QVnH7Bqpu', 'ROLE_USER', 'ACTIVE'),
    (-7, 'erin', 'erin@example.com', '$2a$10$lp2fQITTI2MafSb2t9F3BuH2D2xfqRsRPamkanSIgsh9QVnH7Bqpu', 'ROLE_USER', 'ACTIVE'),
    (-8, 'testuser1', 'test1@example.com', '$2a$10$lp2fQITTI2MafSb2t9F3BuH2D2xfqRsRPamkanSIgsh9QVnH7Bqpu', 'ROLE_USER', 'ACTIVE');

INSERT INTO article (id, title, description, price, created_at, status, category, seller_id) VALUES
                                                                                                 (-1, 'Analysis 1 Mitschrift', 'Enthält alle Vorlesungsinhalte und Übungen.', 9.99, '2025-05-10 12:00:00', 'AVAILABLE', 'LectureScriptCopies', -4),
                                                                                                 (-2, 'Technische Informatik Zusammenfassung', 'Zusammenfassungen und Mindmaps zum gesamten Stoff.', 14.50, '2025-05-11 12:00:00', 'AVAILABLE', 'LectureScriptCopies', -4),
                                                                                                 (-3, 'Lineare Algebra 1 Altklausuren', 'Mit Lösungen zu Altklausuren.', 11.75, '2025-05-12 12:00:00', 'AVAILABLE', 'LectureScriptCopies', -5),
                                                                                                 (-4, 'Grundlagen der Programmierung', 'Beispiele und Erklärung zu den wichtigsten Konzepten.', 10.00, '2025-05-13 12:00:00', 'AVAILABLE', 'LectureScriptCopies', -5),
                                                                                                 (-5, 'Datenbanken Notizen', 'Inklusive SQL-Beispielen und ER-Modellen.', 13.30, '2025-05-14 12:00:00', 'AVAILABLE', 'LectureScriptCopies', -6),
                                                                                                 (-6, 'Betriebssysteme Skriptum', 'Skriptum mit Theorie und Übungen.', 15.20, '2025-05-15 12:00:00', 'AVAILABLE', 'LectureScriptCopies', -6),
                                                                                                 (-7, 'Theoretische Informatik Mindmap', 'Visualisierte Zusammenhänge der wichtigsten Themen.', 8.90, '2025-05-16 12:00:00', 'AVAILABLE', 'LectureScriptCopies', -7),
                                                                                                 (-8, 'Mathematik 2 Zusammenfassung', 'Komprimiertes Material für die Prüfungsvorbereitung.', 12.60, '2025-05-17 12:00:00', 'AVAILABLE', 'LectureScriptCopies', -7),
                                                                                                 (-9, 'Einführung in Java', 'Alle Grundlagen mit Beispielcode.', 10.90, '2025-05-18 12:00:00', 'AVAILABLE', 'LectureScriptCopies', -8),
                                                                                                 (-10, 'Diskrete Mathematik Mitschrift', 'Mitschrift und Übungsangaben mit Lösungen.', 9.70, '2025-05-19 12:00:00', 'AVAILABLE', 'LectureScriptCopies', -8);

-- Reports
INSERT INTO report (reported_id, reporter_id, report_message, status, violationInappropriateContent, violationFraudulentActivity, violationHarassmentSpam, violationProhibitedItems, article_id) VALUES
                                                                                                                              (-8, -4, 'Spam', 'PENDING', TRUE, FALSE, TRUE, FALSE, null),
                                                                                                                              (-8, -5, 'Spam', 'PENDING', FALSE, FALSE, TRUE, FALSE, null),
                                                                                                                              (-8, -6, 'Spam', 'PENDING', TRUE, TRUE, FALSE, FALSE, null),
                                                                                                                              (-8, -7, 'Offensive', 'PENDING', FALSE, TRUE, FALSE, TRUE, null),
                                                                                                                              (-4, -5, 'Harassment', 'PENDING', FALSE, FALSE, TRUE, TRUE, null),
                                                                                                                              (-4, -6, 'Harassment', 'PENDING', TRUE, FALSE, TRUE, FALSE, null);
