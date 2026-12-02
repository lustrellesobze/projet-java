-- =====================================================================
-- V4 : taux de TVA (CU-07) utilisés par l'outil MCP « calculer_tva ».
-- Source : fiche TVA de la Direction générale des impôts (impots.cm),
-- consultée le 2026-12-02 : taux de 17,5 % majoré des centimes
-- additionnels communaux (CAC) de 10 %, soit 19,25 % au total.
-- =====================================================================

-- Nouveau type de taux : les centimes additionnels communaux, calculés sur le montant de la TVA.
ALTER TABLE taux DROP CONSTRAINT taux_type_check;
ALTER TABLE taux ADD CONSTRAINT taux_type_check
    CHECK (type IN ('TVA', 'TVA_CENTIMES_ADDITIONNELS', 'CNPS_PENSION_EMPLOYEUR', 'CNPS_PENSION_SALARIE',
                    'CNPS_ALLOCATIONS_FAMILIALES', 'CNPS_ACCIDENTS_TRAVAIL'));

INSERT INTO source_officielle (intitule, url, organisme, date_consultation)
VALUES ('Fiche TVA : taux général 19,25 % (17,5 % majoré des centimes additionnels communaux de 10 %)',
        'https://impots.cm/sites/default/files/documents/FICHE%20TVA.pdf', 'DGI', DATE '2026-12-02');

INSERT INTO taux (type, valeur, plafond, date_effet, date_fin, source_id)
SELECT t.type, t.valeur, NULL, DATE '2026-01-01', NULL, s.id
FROM source_officielle s,
     (VALUES ('TVA', 17.5000),
             ('TVA_CENTIMES_ADDITIONNELS', 10.0000)) AS t(type, valeur)
WHERE s.organisme = 'DGI' AND s.intitule LIKE 'Fiche TVA%';
