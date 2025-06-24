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
                                                                                                 (-10, 'Diskrete Mathematik Mitschrift', 'Mitschrift und Übungsangaben mit Lösungen.', 9.70, '2025-05-19 12:00:00', 'AVAILABLE', 'LectureScriptCopies', -8),                                                                                                 (-11, 'Analysis 2 Zusammenfassung', 'Vertiefung mit Anwendungsbeispielen.', 10.50, '2025-04-20 14:30:00', 'AVAILABLE', 'LectureScriptCopies', -8),
                                                                                                 (-12, 'TI Schaltkreisübersicht', 'Diagramme und Logikgatter erklärt.', 13.90, '2025-04-21 09:00:00', 'AVAILABLE', 'LectureScriptCopies', -8),
                                                                                                 (-13, 'LA 2 Übungsbeispiele', 'Beispielsammlung mit Lösungen.', 12.25, '2025-04-22 10:45:00', 'SOLD', 'LectureScriptCopies', -8),
                                                                                                 (-14, 'OOP Cheat Sheet', 'Zusammenfassung der Konzepte mit Code-Beispielen.', 11.00, '2025-04-23 16:00:00', 'AVAILABLE', 'LectureScriptCopies', -8),
                                                                                                 (-15, 'SQL Quick Reference', 'Schnellübersicht über alle wichtigen SQL-Befehle.', 8.99, '2025-04-24 11:15:00', 'SOLD', 'LectureScriptCopies', -8),
                                                                                                 (-16, 'Betriebssysteme Fragenkatalog', 'Prüfungsfragen vergangener Semester.', 14.80, '2025-04-25 15:20:00', 'AVAILABLE', 'LectureScriptCopies', -8),
                                                                                                 (-17, 'TI Definitionensammlung', 'Kurz gefasste Definitionen zum schnellen Nachschlagen.', 7.75, '2025-04-26 13:10:00', 'AVAILABLE', 'LectureScriptCopies', -8),
                                                                                                 (-18, 'Mathe 1 Formelsammlung', 'Formeln kompakt auf zwei Seiten.', 6.60, '2025-04-27 08:45:00', 'SOLD', 'LectureScriptCopies', -7),
                                                                                                 (-19, 'JavaScript Einführung', 'Grundlagen der Webentwicklung mit Beispielen.', 10.30, '2025-04-28 12:25:00', 'AVAILABLE', 'LectureScriptCopies', -8),
                                                                                                 (-20, 'Diskrete Mathematik Karteikarten', 'Konzepte auf Karteikartenform.', 9.10, '2025-04-29 10:00:00', 'AVAILABLE', 'LectureScriptCopies', -8);

-- Reports
INSERT INTO report (
    reported_id, reporter_id, report_message, status, created_at,
    violationInappropriateContent, violationFraudulentActivity,
    violationHarassmentSpam, violationProhibitedItems, article_id
) VALUES
      (-8, -4, 'Spam', 'PENDING', '2024-06-20 08:01:00', TRUE,  FALSE, TRUE,  FALSE, NULL),
      (-8, -5, 'Spam', 'PENDING', '2024-06-21 09:15:00', FALSE, FALSE, TRUE,  FALSE, NULL),
      (-8, -6, 'Spam', 'PENDING', '2024-06-22 10:20:00', TRUE,  TRUE,  FALSE, FALSE, NULL),
      (-8, -7, 'Offensive', 'PENDING', '2024-06-23 11:35:00', FALSE, TRUE,  FALSE, TRUE,  NULL),
      (-4, -5, 'Harassment', 'PENDING', '2024-06-24 14:42:00', FALSE, FALSE, TRUE,  TRUE,  NULL),
      (-4, -6, 'Harassment', 'PENDING', '2024-06-25 16:55:00', TRUE,  FALSE, TRUE,  FALSE, NULL),
       (-4, -7, 'Spam', 'RESOLVED', '2024-06-26 12:00:00', FALSE, TRUE, TRUE, FALSE, NULL),
       (-8, -4, 'Scam attempt', 'RESOLVED', '2024-06-27 13:10:00', TRUE, FALSE, FALSE, TRUE, NULL),
        (-8, -5, 'Offensive', 'PENDING', '2024-06-28 14:15:00', FALSE, TRUE, TRUE, TRUE, NULL),
        (-4, -5, 'Duplicate listing', 'RESOLVED', '2024-06-29 15:30:00', FALSE, FALSE, FALSE, TRUE, NULL),
        (-8, -6, 'Spam', 'RESOLVED', '2024-06-30 16:00:00', TRUE, FALSE, TRUE, TRUE, NULL),
        (-4, -7, 'Offensive', 'PENDING', '2024-07-01 11:25:00', TRUE, TRUE, FALSE, FALSE, NULL),
        (-8, -4, 'Harassment', 'RESOLVED', '2024-07-02 17:45:00', TRUE, FALSE, FALSE, FALSE, NULL),
        (-4, -5, 'Spam', 'PENDING', '2024-07-03 09:55:00', FALSE, TRUE, FALSE, TRUE, NULL),
        (-8, -7, 'Scam attempt', 'RESOLVED', '2024-07-04 08:40:00', TRUE, TRUE, TRUE, FALSE, NULL),
        (-4, -6, 'Duplicate', 'PENDING', '2024-07-05 10:15:00', FALSE, FALSE, TRUE, TRUE, NULL);
INSERT INTO report (reported_id, reporter_id, report_message, status, violationInappropriateContent, violationFraudulentActivity, violationHarassmentSpam, violationProhibitedItems, article_id) VALUES
                                                                                                                              (-8, -4, 'Spam', 'PENDING', TRUE, FALSE, TRUE, FALSE, null),
                                                                                                                              (-8, -5, 'Spam', 'PENDING', FALSE, FALSE, TRUE, FALSE, null),
                                                                                                                              (-8, -6, 'Spam', 'PENDING', TRUE, TRUE, FALSE, FALSE, null),
                                                                                                                              (-8, -7, 'Offensive', 'PENDING', FALSE, TRUE, FALSE, TRUE, null),
                                                                                                                              (-4, -5, 'Harassment', 'PENDING', FALSE, FALSE, TRUE, TRUE, null),
                                                                                                                              (-4, -6, 'Harassment', 'PENDING', TRUE, FALSE, TRUE, FALSE, null);
INSERT INTO app_user (id, email, password, username, role, status) VALUES (-10, 'lisa@test.com', '$2a$10$lp2fQITTI2MafSb2t9F3BuH2D2xfqRsRPamkanSIgsh9QVnH7Bqpu', 'Lisa', 'ROLE_USER', 'ACTIVE');
INSERT INTO app_user (id, email, password, username, role, status) VALUES (-11, 'bob@test.com', '$2a$10$lp2fQITTI2MafSb2t9F3BuH2D2xfqRsRPamkanSIgsh9QVnH7Bqpu', 'Bob', 'ROLE_USER', 'ACTIVE');
INSERT INTO article (id, title, description, price, created_at, status, category, seller_id)
VALUES (-100, 'Dummy', 'Dummy Article', 1.00, NOW(), 'AVAILABLE', 'LectureScriptCopies', -10);
