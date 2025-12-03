-- Script de création de la base de données MonLogement pour MySQL
-- Exécuter ces commandes dans MySQL Workbench ou ligne de commande MySQL

-- 1. Créer la base de données
CREATE DATABASE IF NOT EXISTS monlogement 
    CHARACTER SET utf8mb4 
    COLLATE utf8mb4_unicode_ci;

-- 2. Créer un utilisateur dédié (optionnel)
-- CREATE USER 'monlogement_user'@'localhost' IDENTIFIED BY 'monlogement_password';
-- GRANT ALL PRIVILEGES ON monlogement.* TO 'monlogement_user'@'localhost';
-- FLUSH PRIVILEGES;

-- 3. Utiliser la base de données
USE monlogement;

-- 4. Vérifier que la base est bien créée
SHOW TABLES;

-- Note: Les tables seront créées automatiquement par Spring Boot au premier démarrage
-- grâce à la configuration spring.jpa.hibernate.ddl-auto=update
