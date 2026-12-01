-- Exécuté UNE SEULE FOIS, au premier démarrage du conteneur PostgreSQL (volume vide).
-- Une base distincte par microservice : aucun service ne lit les tables d'un autre.
CREATE DATABASE waste_reporting_db;      -- MS1
CREATE DATABASE collection_management_db; -- MS2
CREATE DATABASE recycling_center_db;     -- MS3
CREATE DATABASE waste_management_db;     -- MS4
CREATE DATABASE ai_intelligence_db;      -- MS6
CREATE DATABASE keycloak_db;             -- Keycloak (utilisateurs, rôles)
