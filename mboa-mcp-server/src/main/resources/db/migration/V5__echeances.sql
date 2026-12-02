-- =====================================================================
-- V5 : échéances fiscales et sociales (CU-09) pour l'écran Échéancier
-- et l'outil MCP « lister_echeances ». Relevé du 2026-12-02.
-- =====================================================================

ALTER TABLE echeance
    ADD COLUMN libelle_en  VARCHAR(255),
    ADD COLUMN mois_limite INTEGER CHECK (mois_limite BETWEEN 1 AND 12);

-- Nouveau public « ENTREPRISE » : toutes les entreprises, quel que soit leur régime.
ALTER TABLE echeance DROP CONSTRAINT echeance_type_contribuable_check;
ALTER TABLE echeance ADD CONSTRAINT echeance_type_contribuable_check
    CHECK (type_contribuable IN ('PARTICULIER', 'ENTREPRISE', 'ENTREPRISE_REEL', 'ENTREPRISE_SIMPLIFIE', 'TOUS'));

-- Une échéance annuelle a forcément un mois.
ALTER TABLE echeance ADD CONSTRAINT echeance_annuelle_avec_mois
    CHECK (periodicite <> 'ANNUELLE' OR mois_limite IS NOT NULL);

INSERT INTO source_officielle (intitule, url, organisme, date_consultation) VALUES
('Dates limites DSF, IRPP et IGS 2026 (guide d''après la DGI)',
 'https://lefisk.cm/blog/date-limite-dsf-cameroun-bareme-rav-irpp-igs', 'DGI (via lefisk.cm)', DATE '2026-12-02'),
('Obligations de l''employeur : déclaration et paiement des cotisations',
 'https://africarrieres.com/cameroun/fr/guide/employeur-entreprise/obligations-employeur',
 'CNPS (via africarrieres.com)', DATE '2026-12-02');

INSERT INTO echeance (libelle, libelle_en, type_contribuable, periodicite, jour_limite, mois_limite, source_id)
SELECT v.fr, v.en, v.public, v.periodicite, v.jour, v.mois, s.id
FROM (VALUES
  ('Déclaration et paiement de la TVA du mois précédent',
   'VAT return and payment for the previous month', 'ENTREPRISE', 'MENSUELLE', 15, NULL, 'DGI', 'Fiche TVA'),
  ('Reversement de l''IRPP retenu sur les salaires du mois précédent',
   'Payment of income tax withheld from last month''s salaries', 'ENTREPRISE', 'MENSUELLE', 15, NULL,
   'DGI (via lefisk.cm)', 'Dates limites'),
  ('Déclaration des salaires et paiement des cotisations CNPS du mois précédent',
   'Salary declaration and payment of CNPS contributions for the previous month', 'ENTREPRISE', 'MENSUELLE', 15, NULL,
   'CNPS (via africarrieres.com)', 'Obligations'),
  ('Acompte trimestriel de l''impôt général synthétique (IGS)',
   'Quarterly instalment of the general synthetic tax (IGS)', 'ENTREPRISE_SIMPLIFIE', 'TRIMESTRIELLE', 15, NULL,
   'DGI (via lefisk.cm)', 'Dates limites'),
  ('Déclaration annuelle de l''impôt général synthétique (IGS)',
   'Annual general synthetic tax (IGS) return', 'ENTREPRISE_SIMPLIFIE', 'ANNUELLE', 15, 3,
   'DGI (via lefisk.cm)', 'Dates limites'),
  ('Déclaration statistique et fiscale (DSF) et solde de l''impôt sur les sociétés',
   'Statistical and tax return (DSF) and corporate income tax balance', 'ENTREPRISE_REEL', 'ANNUELLE', 15, 3,
   'DGI (via lefisk.cm)', 'Dates limites'),
  ('Déclaration annuelle de l''IRPP (revenus non salariaux, fonciers ou de plusieurs activités)',
   'Annual personal income tax return (non-salary, property or multiple incomes)', 'PARTICULIER', 'ANNUELLE', 30, 6,
   'DGI (via lefisk.cm)', 'Dates limites')
) AS v(fr, en, public, periodicite, jour, mois, organisme, debut_intitule)
JOIN source_officielle s ON s.organisme = v.organisme AND s.intitule LIKE v.debut_intitule || '%';
