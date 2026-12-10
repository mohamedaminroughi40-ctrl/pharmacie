-- PharmaFlow : script de creation de la base de donnees (MySQL 8+)
-- Base sur le MCD (CMD) du projet.

CREATE DATABASE IF NOT EXISTS pharmaflow
  CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE pharmaflow;
SET NAMES utf8mb4;

CREATE TABLE IF NOT EXISTS pharmacien (
  id_pharm       INT AUTO_INCREMENT PRIMARY KEY,
  nom_pharm      VARCHAR(50)  NOT NULL,
  prenom_pharm   VARCHAR(50)  NOT NULL,
  login_pharm    VARCHAR(30)  NOT NULL UNIQUE,
  password_pharm VARCHAR(255) NOT NULL,          -- format "sel$hash" (SHA-256), jamais en clair
  tele_pharm     VARCHAR(20),
  email_pharm    VARCHAR(100)
);

CREATE TABLE IF NOT EXISTS categorie (
  id_cat    INT AUTO_INCREMENT PRIMARY KEY,
  label_cat VARCHAR(80) NOT NULL UNIQUE,
  desc_cat  VARCHAR(255)
);

CREATE TABLE IF NOT EXISTS medicament (
  id_med        INT AUTO_INCREMENT PRIMARY KEY,
  nom_med       VARCHAR(100) NOT NULL,
  desc_med      VARCHAR(255),
  prix_unitaire DECIMAL(10,2) NOT NULL CHECK (prix_unitaire > 0),
  seuil_minimal INT NOT NULL DEFAULT 0 CHECK (seuil_minimal >= 0)
);

-- association appartenir (Medicament 1,N - Categorie 1,N)
CREATE TABLE IF NOT EXISTS appartenir (
  id_med INT NOT NULL,
  id_cat INT NOT NULL,
  PRIMARY KEY (id_med, id_cat),
  FOREIGN KEY (id_med) REFERENCES medicament(id_med) ON DELETE CASCADE,
  FOREIGN KEY (id_cat) REFERENCES categorie(id_cat)  ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS fournisseur (
  id_fourn      INT AUTO_INCREMENT PRIMARY KEY,
  nom_fourn     VARCHAR(100) NOT NULL,
  email_fourn   VARCHAR(100),
  tele_fourn    VARCHAR(20),
  adresse_fourn VARCHAR(255)
);

-- association garantir (Fournisseur - Medicament)
CREATE TABLE IF NOT EXISTS garantir (
  id_fourn INT NOT NULL,
  id_med   INT NOT NULL,
  PRIMARY KEY (id_fourn, id_med),
  FOREIGN KEY (id_fourn) REFERENCES fournisseur(id_fourn) ON DELETE CASCADE,
  FOREIGN KEY (id_med)   REFERENCES medicament(id_med)    ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS stock (
  id_stock      INT AUTO_INCREMENT PRIMARY KEY,
  label_stock   VARCHAR(80) NOT NULL,
  adresse_stock VARCHAR(255)
);

-- association stocker (Stock - Medicament) : quantite_stock
CREATE TABLE IF NOT EXISTS stocker (
  id_stock       INT NOT NULL,
  id_med         INT NOT NULL,
  quantite_stock INT NOT NULL DEFAULT 0 CHECK (quantite_stock >= 0),
  PRIMARY KEY (id_stock, id_med),
  FOREIGN KEY (id_stock) REFERENCES stock(id_stock)    ON DELETE CASCADE,
  FOREIGN KEY (id_med)   REFERENCES medicament(id_med) ON DELETE CASCADE
);

-- association remplir (Fournisseur - Stock) : quantite_fourn
CREATE TABLE IF NOT EXISTS remplir (
  id_fourn       INT NOT NULL,
  id_stock       INT NOT NULL,
  quantite_fourn INT NOT NULL CHECK (quantite_fourn > 0),
  PRIMARY KEY (id_fourn, id_stock),
  FOREIGN KEY (id_fourn) REFERENCES fournisseur(id_fourn) ON DELETE CASCADE,
  FOREIGN KEY (id_stock) REFERENCES stock(id_stock)       ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS client (
  id_cl      INT AUTO_INCREMENT PRIMARY KEY,
  nom_cl     VARCHAR(50) NOT NULL,
  prenom_cl  VARCHAR(50) NOT NULL,
  email_cl   VARCHAR(100),
  tele_cl    VARCHAR(20),
  adresse_cl VARCHAR(255)
);

-- association gerer : une vente est geree par un seul pharmacien (1,1)
CREATE TABLE IF NOT EXISTS vente (
  id_vt         INT AUTO_INCREMENT PRIMARY KEY,
  date_vt       DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  montant_total DECIMAL(10,2) NOT NULL DEFAULT 0,
  id_pharm      INT NOT NULL,
  id_cl         INT NULL,
  FOREIGN KEY (id_pharm) REFERENCES pharmacien(id_pharm),
  FOREIGN KEY (id_cl)    REFERENCES client(id_cl)
);

-- association acheter (Vente - Medicament) : quantite_med
CREATE TABLE IF NOT EXISTS acheter (
  id_vt        INT NOT NULL,
  id_med       INT NOT NULL,
  quantite_med INT NOT NULL CHECK (quantite_med > 0),
  PRIMARY KEY (id_vt, id_med),
  FOREIGN KEY (id_vt)  REFERENCES vente(id_vt)       ON DELETE CASCADE,
  FOREIGN KEY (id_med) REFERENCES medicament(id_med)
);

-- Compte de test : login = admin / mot de passe = admin123
INSERT INTO pharmacien (nom_pharm, prenom_pharm, login_pharm, password_pharm, tele_pharm, email_pharm)
VALUES ('Admin', 'Pharmacien', 'admin',
        '4ebe8e23dcd6a73746c294374c35b67f$cff88592c8a7ee00e63ac420664e4f44523c9a56b573531f84463e7149d3d3f8',
        '0600000000', 'admin@pharmaflow.local')
ON DUPLICATE KEY UPDATE login_pharm = login_pharm;

-- ===== Donnees de depart =====

-- Stock principal utilise par l'application (id 1)
INSERT INTO stock (id_stock, label_stock, adresse_stock)
VALUES (1, 'Stock principal', 'Officine')
ON DUPLICATE KEY UPDATE id_stock = id_stock;

-- Categories de depart
INSERT INTO categorie (label_cat, desc_cat) VALUES
  ('Antalgique et antipyrétique', 'Douleur et fièvre'),
  ('Antibiotique', 'Infections bactériennes'),
  ('Anti-inflammatoire', 'Inflammations'),
  ('Antiallergique', 'Allergies'),
  ('Gastro-entérologie', 'Digestion'),
  ('Cardiologie', 'Coeur et tension'),
  ('Diabète', 'Traitement du diabète'),
  ('Dermatologie', 'Peau'),
  ('Vitamines et compléments', 'Compléments alimentaires'),
  ('Parapharmacie', 'Produits de parapharmacie')
ON DUPLICATE KEY UPDATE label_cat = label_cat;
