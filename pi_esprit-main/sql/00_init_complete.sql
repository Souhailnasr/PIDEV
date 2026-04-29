-- ============================================================
-- Script d'initialisation COMPLET de la base souhail_events
-- A executer une seule fois pour initialiser les DEUX projets
--    (desktop JavaFX + web Symfony).
--
-- Commande :
--   mysql -u root -p < 00_init_complete.sql
-- ou via phpMyAdmin : Import > ce fichier > Executer
-- ============================================================

DROP DATABASE IF EXISTS souhail_events;
CREATE DATABASE souhail_events CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE souhail_events;

-- ----------------------------------------------------------------
-- 3 tables partagees entre JavaFX et Symfony
-- ----------------------------------------------------------------
CREATE TABLE users (
  id            INT AUTO_INCREMENT PRIMARY KEY,
  nom           VARCHAR(100) NOT NULL,
  email         VARCHAR(150) NOT NULL UNIQUE,
  password_hash VARCHAR(255) NOT NULL,
  role          ENUM('ADMIN','CLIENT') NOT NULL DEFAULT 'CLIENT',
  telephone     VARCHAR(30) DEFAULT NULL,
  created_at    TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

CREATE TABLE evenements (
  id          INT AUTO_INCREMENT PRIMARY KEY,
  titre       VARCHAR(150) NOT NULL,
  description TEXT,
  lieu        VARCHAR(200) NOT NULL,
  date_event  DATETIME NOT NULL,
  prix        DECIMAL(10,2) NOT NULL DEFAULT 0.00,
  capacite    INT NOT NULL,
  image_path  VARCHAR(255) DEFAULT NULL,
  created_at  TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

CREATE TABLE reservations (
  id                INT AUTO_INCREMENT PRIMARY KEY,
  user_id           INT NOT NULL,
  evenement_id      INT NOT NULL,
  nb_places         INT NOT NULL DEFAULT 1,
  statut            ENUM('EN_ATTENTE','PAYEE','ANNULEE') NOT NULL DEFAULT 'EN_ATTENTE',
  stripe_payment_id VARCHAR(255) DEFAULT NULL,
  date_reservation  TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (user_id)      REFERENCES users(id)      ON DELETE CASCADE,
  FOREIGN KEY (evenement_id) REFERENCES evenements(id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- ----------------------------------------------------------------
-- 2 tables supplementaires pour Symfony uniquement
-- (messenger + reset password bundle)
-- ----------------------------------------------------------------
CREATE TABLE reset_password_request (
  id INT AUTO_INCREMENT NOT NULL,
  selector VARCHAR(20) NOT NULL,
  hashed_token VARCHAR(100) NOT NULL,
  requested_at DATETIME NOT NULL,
  expires_at DATETIME NOT NULL,
  user_id INT NOT NULL,
  INDEX IDX_7CE748AA76ED395 (user_id),
  PRIMARY KEY (id),
  CONSTRAINT FK_7CE748AA76ED395 FOREIGN KEY (user_id) REFERENCES users (id)
) DEFAULT CHARACTER SET utf8mb4 ENGINE=InnoDB;

CREATE TABLE messenger_messages (
  id BIGINT AUTO_INCREMENT NOT NULL,
  body LONGTEXT NOT NULL,
  headers LONGTEXT NOT NULL,
  queue_name VARCHAR(190) NOT NULL,
  created_at DATETIME NOT NULL,
  available_at DATETIME NOT NULL,
  delivered_at DATETIME DEFAULT NULL,
  INDEX IDX_messenger_qname (queue_name, available_at, delivered_at, id),
  PRIMARY KEY (id)
) DEFAULT CHARACTER SET utf8mb4 ENGINE=InnoDB;

-- ----------------------------------------------------------------
-- Donnees de demo (evenements)
-- NOTE : le compte admin (admin@souhail.com / Admin123!) est cree
-- automatiquement par JavaFX au 1er lancement (classe SeedData).
-- ----------------------------------------------------------------
INSERT INTO evenements (titre, description, lieu, date_event, prix, capacite) VALUES
  ('Concert Jazz Night', 'Soiree jazz acoustique avec trio', 'Salle Apollon, Tunis', '2026-06-15 20:00:00', 45.00, 150),
  ('Conference Tech 2026', 'Conference annuelle sur l IA et le cloud', 'Palais des congres', '2026-07-10 09:00:00', 120.00, 400),
  ('Festival Street Food', 'Cuisine du monde en plein air', 'Parc Belvedere', '2026-08-05 18:00:00', 15.00, 1000);
