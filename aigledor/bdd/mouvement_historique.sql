-- =============================================================================
-- Script : Gestion des mouvements et de l'historique professionnel du personnel
-- Date   : 16/11/2026
-- Base de données : PostgreSQL (aigledor)
-- Framework       : APJ (apj-core.jar / apj-core2.jar)
-- =============================================================================

-- 1. Séquence pour la génération des clés primaires
CREATE SEQUENCE IF NOT EXISTS seq_mouvement_historique START WITH 1 INCREMENT BY 1;

-- 2. Fonction PL/pgSQL appelée par makePK(c) avec le préfixe 'MVT'
CREATE OR REPLACE FUNCTION get_seq_mouvement_historique() RETURNS bigint
    LANGUAGE plpgsql
    AS $$
BEGIN
    RETURN nextval('seq_mouvement_historique');
END;
$$;

-- 3. Table des mouvements professionnels (Historique immuable et cumulatif)
CREATE TABLE IF NOT EXISTS mouvement_historique (
    id VARCHAR(50) NOT NULL PRIMARY KEY,
    idpersonnel VARCHAR(255) NOT NULL,
    idposte VARCHAR(100),
    iddepartement VARCHAR(255),
    idmagasin VARCHAR(100),
    datemouvement DATE NOT NULL,
    statut VARCHAR(50) NOT NULL,
    remarque VARCHAR(255),
    CONSTRAINT fk_mvt_personnel FOREIGN KEY (idpersonnel) REFERENCES personnel(id) ON DELETE CASCADE,
    CONSTRAINT fk_mvt_poste FOREIGN KEY (idposte) REFERENCES poste(id) ON DELETE SET NULL,
    CONSTRAINT fk_mvt_departement FOREIGN KEY (iddepartement) REFERENCES departement(id) ON DELETE SET NULL,
    CONSTRAINT chk_mvt_statut CHECK (statut IN ('EMBAUCHE', 'DEBAUCHE'))
);

-- Migration pour les bases ou la table existe deja
ALTER TABLE mouvement_historique ADD COLUMN IF NOT EXISTS idmagasin VARCHAR(100);
DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM pg_constraint
        WHERE conname = 'fk_mvt_magasin'
    ) THEN
        ALTER TABLE mouvement_historique
            ADD CONSTRAINT fk_mvt_magasin FOREIGN KEY (idmagasin)
            REFERENCES magasin2(id) ON DELETE SET NULL;
    END IF;
END $$;

-- Index pour optimiser les filtres par personnel et par date
CREATE INDEX IF NOT EXISTS idx_mvt_pers_date ON mouvement_historique(idpersonnel, datemouvement DESC, id DESC);

-- 4. Vue pour la consultation de l'historique complet avec libellés
CREATE OR REPLACE VIEW v_mouvement_historique_lib AS
SELECT 
    mh.id,
    mh.idpersonnel,
    p.nom AS personnelnom,
    mh.idposte,
    pos.val AS postelib,
    mh.iddepartement,
    dep.val AS departementlib,
    mh.datemouvement,
    mh.statut,
    mh.remarque,
    mh.idmagasin,
    mag.val AS magasinlib
FROM mouvement_historique mh
LEFT JOIN personnel p ON p.id = mh.idpersonnel
LEFT JOIN poste pos ON pos.id = mh.idposte
LEFT JOIN departement dep ON dep.id = mh.iddepartement
LEFT JOIN magasin2 mag ON mag.id = mh.idmagasin;

-- 5. Vue pour afficher la situation actuelle de chaque employé (Liste du personnel)
CREATE OR REPLACE VIEW v_personnel_actuel AS
WITH dernier_mouvement AS (
    SELECT DISTINCT ON (idpersonnel) 
        id AS idmouvement,
        idpersonnel,
        idposte,
        iddepartement,
        datemouvement AS datederniermouvement,
        statut,
        idmagasin
    FROM mouvement_historique
    ORDER BY idpersonnel, datemouvement DESC, id DESC
),
premiere_embauche AS (
    SELECT 
        idpersonnel,
        MIN(datemouvement) AS dateembauche
    FROM mouvement_historique
    WHERE statut = 'EMBAUCHE'
    GROUP BY idpersonnel
)
SELECT 
    p.id,
    p.nom,
    p.telephone,
    p.mail,
    p.adresse,
    dm.idmouvement,
    dm.idposte,
    pos.val AS postelib,
    dm.iddepartement,
    dep.val AS departementlib,
    dm.datederniermouvement,
    COALESCE(dm.statut, 'NON_DEFINI') AS statut,
    pe.dateembauche,
    dm.idmagasin,
    mag.val AS magasinlib
FROM personnel p
LEFT JOIN dernier_mouvement dm ON dm.idpersonnel = p.id
LEFT JOIN premiere_embauche pe ON pe.idpersonnel = p.id
LEFT JOIN poste pos ON pos.id = dm.idposte
LEFT JOIN departement dep ON dep.id = dm.iddepartement
LEFT JOIN magasin2 mag ON mag.id = dm.idmagasin;

-- 6. Intégration dans le menu dynamique latéral (Navbar)
-- Sous la section "Configurations" (MNDN00000002111), juste au-dessus de "Caisse" (rang 2)

INSERT INTO menudynamique (id, libelle, icone, href, rang, niveau, id_pere) 
VALUES (
    'MENDYN_PERS_PRO_LISTE',
    'Situation professionnelle',
    'badge',
    'module.jsp?but=personnel/personnel-pro-liste.jsp',
    1,
    2,
    'MNDN00000002111'
);