-- Tables additionnelles requises uniquement par Symfony (non partagees avec JavaFX).
-- A executer une seule fois contre la base souhail_events.

USE souhail_events;

CREATE TABLE IF NOT EXISTS reset_password_request (
  id INT AUTO_INCREMENT NOT NULL,
  selector VARCHAR(20) NOT NULL,
  hashed_token VARCHAR(100) NOT NULL,
  requested_at DATETIME NOT NULL,
  expires_at DATETIME NOT NULL,
  user_id INT NOT NULL,
  INDEX IDX_7CE748AA76ED395 (user_id),
  PRIMARY KEY (id),
  CONSTRAINT FK_7CE748AA76ED395 FOREIGN KEY (user_id) REFERENCES users (id)
) DEFAULT CHARACTER SET utf8mb4;

CREATE TABLE IF NOT EXISTS messenger_messages (
  id BIGINT AUTO_INCREMENT NOT NULL,
  body LONGTEXT NOT NULL,
  headers LONGTEXT NOT NULL,
  queue_name VARCHAR(190) NOT NULL,
  created_at DATETIME NOT NULL,
  available_at DATETIME NOT NULL,
  delivered_at DATETIME DEFAULT NULL,
  INDEX IDX_messenger_qname (queue_name, available_at, delivered_at, id),
  PRIMARY KEY (id)
) DEFAULT CHARACTER SET utf8mb4;
