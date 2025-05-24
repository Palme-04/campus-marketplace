DROP TABLE IF EXISTS report;
DROP TABLE IF EXISTS payment;
DROP TABLE IF EXISTS message;
DROP TABLE IF EXISTS chat;
DROP TABLE IF EXISTS article_image;
DROP TABLE IF EXISTS wishlist_map;
DROP TABLE IF EXISTS article;
DROP TABLE IF EXISTS app_user;
DROP TABLE IF EXISTS blocklist_map;

CREATE TABLE IF NOT EXISTS app_user (
                                        id INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                                        username VARCHAR(50) UNIQUE NOT NULL,
                                        email VARCHAR(100) UNIQUE NOT NULL,
                                        password VARCHAR(100) NOT NULL,
                                        role VARCHAR(20) NOT NULL,
                                        status VARCHAR(20) NOT NULL,
                                        report_log VARCHAR(20),
                                        image_path VARCHAR(512),
                                        image_media_type VARCHAR(255),
                                        zip_code VARCHAR(4),
                                        city VARCHAR(255),
                                        description VARCHAR(4095),
                                        firstname VARCHAR(50),
                                        lastname VARCHAR(50)
);

CREATE TABLE IF NOT EXISTS article (
                                       id INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                                       title VARCHAR(100) NOT NULL,
                                       description CLOB NOT NULL,
                                       price DOUBLE NOT NULL,
                                       created_at TIMESTAMP NOT NULL,
                                       status VARCHAR(20) NOT NULL DEFAULT 'AVAILABLE',
                                       category VARCHAR(50) NOT NULL DEFAULT 'AlgebraBooks',
                                       seller_id INT NOT NULL
);

CREATE TABLE IF NOT EXISTS wishlist_map (
                                            id INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                                            user_id INT NOT NULL,
                                            article_id INT NOT NULL
);

CREATE TABLE IF NOT EXISTS article_image (
                                             id INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                                             article_id INT NOT NULL,
                                             url CLOB NOT NULL
);

CREATE TABLE IF NOT EXISTS chat (
                                    id INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                                    article_id INT NOT NULL,
                                    user1_id INT NOT NULL,
                                    user2_id INT NOT NULL
);

CREATE TABLE IF NOT EXISTS message (
                                       id INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                                       chat_id INT NOT NULL,
                                       sender_id INT NOT NULL,
                                       content CLOB NOT NULL,
                                       timestamp TIMESTAMP NOT NULL
);

CREATE TABLE IF NOT EXISTS payment (
                                       id INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                                       buyer_id INT NOT NULL,
                                       article_id INT NOT NULL,
                                       amount DOUBLE NOT NULL,
                                       method VARCHAR(50) NOT NULL,
                                       status VARCHAR(20) NOT NULL,
                                       paid_at TIMESTAMP
);

CREATE TABLE IF NOT EXISTS report (
                                      id INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                                      reported_id INT NOT NULL,
                                      reporter_id INT NOT NULL,
                                      report_message CLOB,
                                      status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
                                      created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                      violation_1 BOOLEAN NOT NULL,
                                      violation_2 BOOLEAN NOT NULL,
                                      violation_3 BOOLEAN NOT NULL,
                                      violation_4 BOOLEAN NOT NULL
);

CREATE TABLE IF NOT EXISTS blocklist_map (
                                    id INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                                    user_id INT NOT NULL,
                                    block_id INT NOT NULL
);

-- foreign keys
ALTER TABLE wishlist_map
    ADD FOREIGN KEY (user_id) REFERENCES app_user(id) ON DELETE CASCADE;
ALTER TABLE wishlist_map
  ADD FOREIGN KEY (article_id) REFERENCES article(id) ON DELETE CASCADE;

ALTER TABLE article
    ADD FOREIGN KEY (seller_id) REFERENCES app_user(id);

ALTER TABLE article_image
    ADD FOREIGN KEY (article_id) REFERENCES article(id) ON DELETE CASCADE;

ALTER TABLE chat
    ADD FOREIGN KEY (article_id) REFERENCES article(id);
ALTER TABLE chat
  ADD FOREIGN KEY (user1_id)   REFERENCES app_user(id);
ALTER TABLE chat
  ADD FOREIGN KEY (user2_id)   REFERENCES app_user(id);

ALTER TABLE message
    ADD FOREIGN KEY (chat_id)   REFERENCES chat(id);
ALTER TABLE message
  ADD FOREIGN KEY (sender_id) REFERENCES app_user(id);

ALTER TABLE payment
    ADD FOREIGN KEY (buyer_id)   REFERENCES app_user(id);
ALTER TABLE payment
  ADD FOREIGN KEY (article_id) REFERENCES article(id);

ALTER TABLE report
    ADD FOREIGN KEY (reported_id) REFERENCES app_user(id);
ALTER TABLE report
  ADD FOREIGN KEY (reporter_id) REFERENCES app_user(id);

ALTER TABLE blocklist_map
    ADD FOREIGN KEY (user_id) REFERENCES app_user(id);
ALTER TABLE blocklist_map
    ADD FOREIGN KEY (block_id) REFERENCES app_user(id);