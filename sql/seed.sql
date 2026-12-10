-- PharmaFlow : donnees de depart (a executer une fois si la base existe deja)
USE pharmaflow;
SET NAMES utf8mb4;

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
