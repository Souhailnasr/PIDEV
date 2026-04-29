-- ============================================================
-- Schema MySQL - Application gestion evenements (souhail-events)
-- Charset utf8mb4 pour supporter les accents et emojis
-- Execute : mysql -u root -p < schema.sql
-- ============================================================

DROP DATABASE IF EXISTS souhail_events;
CREATE DATABASE souhail_events CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE souhail_events;

-- ----------------------------------------------------------------
-- Table users : admin + clients (un seul schema, role discrimine)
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

-- ----------------------------------------------------------------
-- Table evenements
-- ----------------------------------------------------------------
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

-- ----------------------------------------------------------------
-- Table reservations (jointure exigee par le cahier des charges)
-- ----------------------------------------------------------------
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
-- Seed : les utilisateurs (admin par defaut inclus) sont crees
-- par l'application au 1er lancement via SeedData.run()
-- Cela evite les hashs BCrypt codes en dur dans le SQL.
-- ----------------------------------------------------------------

-- Evenements de demo
INSERT INTO evenements (titre, description, lieu, date_event, prix, capacite) VALUES
  ('Concert Jazz Night', 'Soiree jazz acoustique avec trio', 'Salle Apollon, Tunis', '2026-06-15 20:00:00', 45.00, 150),
  ('Conference Tech 2026', 'Conference annuelle sur l IA et le cloud', 'Palais des congres', '2026-07-10 09:00:00', 120.00, 400),
  ('Festival Street Food', 'Cuisine du monde en plein air', 'Parc Belvedere', '2026-08-05 18:00:00', 15.00, 1000);
