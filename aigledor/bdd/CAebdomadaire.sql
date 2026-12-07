INSERT INTO MENUDYNAMIQUE (ID, LIBELLE, ICONE, HREF, RANG, NIVEAU, ID_PERE)
VALUES (
    'MNDN00000001148',
    'Nombre de ventes hebdomadaires',
    'bar_chart',
    'module.jsp?but=vente/analyse/ca-hebdomadaire.jsp',
    9,
    3,
    'MNDN000000010'
)
ON CONFLICT (ID) DO UPDATE
SET LIBELLE = EXCLUDED.LIBELLE,
    ICONE = EXCLUDED.ICONE,
    HREF = EXCLUDED.HREF,
    RANG = EXCLUDED.RANG,
    NIVEAU = EXCLUDED.NIVEAU,
    ID_PERE = EXCLUDED.ID_PERE;

CREATE OR REPLACE VIEW CA_EBDOMADAIRE AS
WITH
  ca_base AS (
    SELECT
      v.daty,
      EXTRACT(
        year
        FROM
          v.daty
      )::integer AS annee,
      EXTRACT(
        month
        FROM
          v.daty
      )::integer AS mois,
      date_trunc('month'::text, v.daty)::date AS m_start,
      (
        date_trunc('month'::text, v.daty) + '1 mon -1 days'::interval
      )::date AS m_end,
      EXTRACT(
        day
        FROM
          v.daty
      )::integer AS d_num,
      EXTRACT(
        isodow
        FROM
          date_trunc('month'::text, v.daty)
      )::integer AS iso_dow,
      COALESCE(v.montant, 0::numeric) AS montant
    FROM
      ca_journalier_union_gp v
    WHERE
      v.daty IS NOT NULL
  ),
  ca_semaine_calc AS (
    SELECT
      ca_base.daty,
      ca_base.annee,
      ca_base.mois,
      ca_base.m_start,
      ca_base.m_end,
      ceil(
        (ca_base.d_num + ca_base.iso_dow - 1)::numeric / 7.0
      )::integer AS numsemaine,
      ca_base.m_start + (7 - ca_base.iso_dow) % 7 AS first_sunday,
      ca_base.montant
    FROM
      ca_base
  ),
  ca_par_semaine AS (
    SELECT
      ca_semaine_calc.annee,
      ca_semaine_calc.mois,
      ca_semaine_calc.numsemaine,
      ca_semaine_calc.annee AS anneeiso,
      CASE
        WHEN ca_semaine_calc.numsemaine = 1 THEN ca_semaine_calc.m_start
        ELSE ca_semaine_calc.first_sunday + 1 + (ca_semaine_calc.numsemaine - 2) * 7
      END AS datedebutsemaine,
      CASE
        WHEN ca_semaine_calc.numsemaine = 1 THEN ca_semaine_calc.first_sunday
        ELSE LEAST(
          ca_semaine_calc.first_sunday + 1 + (ca_semaine_calc.numsemaine - 2) * 7 + 6,
          ca_semaine_calc.m_end
        )
      END AS datefinsemaine,
      (ca_semaine_calc.annee::text || '-S'::text) || lpad(ca_semaine_calc.numsemaine::text, 2, '0'::text) AS semaine,
      ca_semaine_calc.montant
    FROM
      ca_semaine_calc
  ),
  ventes_base AS (
    SELECT DISTINCT
      v.idvente,
      EXTRACT(
        year
        FROM
          v.daty
      )::integer AS annee,
      EXTRACT(
        month
        FROM
          v.daty
      )::integer AS mois,
      EXTRACT(
        day
        FROM
          v.daty
      )::integer AS d_num,
      EXTRACT(
        isodow
        FROM
          date_trunc('month'::text, v.daty)
      )::integer AS iso_dow
    FROM
      vente_details_cpl_2_visee v
    WHERE
      v.daty IS NOT NULL
      AND v.idvente IS NOT NULL
  ),
  ventes_semaine_calc AS (
    SELECT
      ventes_base.idvente,
      ventes_base.annee,
      ventes_base.mois,
      ceil(
        (ventes_base.d_num + ventes_base.iso_dow - 1)::numeric / 7.0
      )::integer AS numsemaine
    FROM
      ventes_base
  ),
  ventes_par_semaine AS (
    SELECT
      ventes_semaine_calc.annee,
      ventes_semaine_calc.mois,
      ventes_semaine_calc.numsemaine,
      count(DISTINCT ventes_semaine_calc.idvente) AS nombreventes
    FROM
      ventes_semaine_calc
    GROUP BY
      ventes_semaine_calc.annee,
      ventes_semaine_calc.mois,
      ventes_semaine_calc.numsemaine
  )
SELECT
  cps.datedebutsemaine,
  cps.datefinsemaine,
  cps.annee,
  cps.mois,
  cps.numsemaine,
  cps.anneeiso,
  cps.semaine,
  sum(cps.montant)::numeric(20, 2) AS montant,
  max(COALESCE(vps.nombreventes, 0::bigint)) AS nombreventes
FROM
  ca_par_semaine cps
  LEFT JOIN ventes_par_semaine vps ON vps.annee = cps.annee
  AND vps.mois = cps.mois
  AND vps.numsemaine = cps.numsemaine
GROUP BY
  cps.annee,
  cps.mois,
  cps.numsemaine,
  cps.anneeiso,
  cps.datedebutsemaine,
  cps.datefinsemaine,
  cps.semaine
ORDER BY
  cps.datedebutsemaine;