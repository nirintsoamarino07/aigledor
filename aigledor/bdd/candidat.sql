-- =============================================================================
-- Script : Gestion des Candidats et Processus d'Embauche
-- Date   : 20/11/2026
-- Base de données : PostgreSQL (aigledor)
-- =============================================================================

-- 1. Ajout de la colonne qualif_min dans la table poste
ALTER TABLE poste ADD COLUMN IF NOT EXISTS qualif_min NUMERIC(10, 2) DEFAULT 0;

-- 2. Séquence pour la génération des clés primaires des candidats
CREATE SEQUENCE IF NOT EXISTS seq_candidat START WITH 1 INCREMENT BY 1;

-- 3. Fonction PL/pgSQL appelée par makePK(c) avec le préfixe 'CAN'
CREATE OR REPLACE FUNCTION get_seq_candidat() RETURNS bigint
    LANGUAGE plpgsql
    AS $$
BEGIN
    RETURN nextval('seq_candidat');
END;
$$;

-- 4. Table des candidats (Création si inexistante)
CREATE TABLE IF NOT EXISTS candidat (
    id VARCHAR(255) NOT NULL PRIMARY KEY,
    nom VARCHAR(255),
    telephone VARCHAR(255),
    mail VARCHAR(255),
    adresse VARCHAR(255),
    remarque VARCHAR(255),
    compte VARCHAR(100),
    idposte VARCHAR(100),
    scorequalif NUMERIC(10, 2) DEFAULT 0,
    statut INT DEFAULT 1
);

-- 4.bis. Migration / Mise à niveau si la table candidat existait déjà dans la base
ALTER TABLE candidat ADD COLUMN IF NOT EXISTS idposte VARCHAR(100);
ALTER TABLE candidat ADD COLUMN IF NOT EXISTS scorequalif NUMERIC(10, 2) DEFAULT 0;
ALTER TABLE candidat ADD COLUMN IF NOT EXISTS statut INT DEFAULT 1;
ALTER TABLE candidat ADD COLUMN IF NOT EXISTS mail VARCHAR(255);
ALTER TABLE candidat ADD COLUMN IF NOT EXISTS adresse VARCHAR(255);
ALTER TABLE candidat ADD COLUMN IF NOT EXISTS remarque VARCHAR(255);
ALTER TABLE candidat ADD COLUMN IF NOT EXISTS compte VARCHAR(100);

-- Si la colonne email existait de l'ancienne table, on peut copier vers mail si mail est vide
DO $$
BEGIN
    IF EXISTS (
        SELECT 1 FROM information_schema.columns 
        WHERE table_name = 'candidat' AND column_name = 'email'
    ) THEN
        UPDATE candidat SET mail = email WHERE mail IS NULL AND email IS NOT NULL;
    END IF;
END $$;

UPDATE candidat SET statut = 1 WHERE statut IS NULL;
UPDATE candidat SET scorequalif = 0 WHERE scorequalif IS NULL;

-- Clé étrangère vers poste
DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM pg_constraint WHERE conname = 'fk_candidat_poste'
    ) THEN
        ALTER TABLE candidat
            ADD CONSTRAINT fk_candidat_poste FOREIGN KEY (idposte)
            REFERENCES poste(id) ON DELETE SET NULL;
    END IF;
END $$;

-- Index sur le poste et le statut
CREATE INDEX IF NOT EXISTS idx_candidat_poste ON candidat(idposte);
CREATE INDEX IF NOT EXISTS idx_candidat_statut ON candidat(statut);

-- 5. Vue enrichie pour la liste et la fiche du candidat
CREATE OR REPLACE VIEW v_candidat_lib AS
SELECT 
    c.id,
    c.nom,
    c.telephone,
    c.mail,
    c.adresse,
    c.remarque,
    c.compte,
    c.idposte,
    pos.val AS postelib,
    COALESCE(c.scorequalif, 0) AS scorequalif,
    COALESCE(c.statut, 1) AS statut,
    COALESCE(pos.qualif_min, 0) AS postequalifmin,
    CASE 
        WHEN c.statut = 11 THEN 'Embauch&eacute;'
        ELSE 'En attente'
    END AS statutlib
FROM candidat c
LEFT JOIN poste pos ON pos.id = c.idposte;

-- 6. Intégration dans le menu dynamique latéral (Navbar)
DELETE FROM menudynamique WHERE id = 'MENDYN_CANDIDAT_LISTE';

INSERT INTO menudynamique (id, libelle, icone, href, rang, niveau, id_pere) 
VALUES (
    'MENDYN_CANDIDAT_LISTE',
    'Candidats',
    'users',
    'module.jsp?but=candidat/candidat-liste.jsp',
    2,
    2,
    'MNDN00000002111'
);

ALTER TABLE personnel ADD COLUMN IF NOT EXISTS date_embauche date;