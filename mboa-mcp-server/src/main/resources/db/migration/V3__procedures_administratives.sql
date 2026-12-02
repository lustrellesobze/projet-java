-- =====================================================================
-- V3 : procédures administratives (CU-06) consultables par l'outil MCP
-- « rechercher_procedure ».
-- Informations relevées le 2026-12-02. Les montants et délais changent :
-- l'administrateur les vérifie et les met à jour depuis le back-office.
-- =====================================================================

ALTER TABLE procedure
    ADD COLUMN mots_cles   VARCHAR(500) NOT NULL DEFAULT '',
    ADD COLUMN remarque_fr VARCHAR(500),
    ADD COLUMN remarque_en VARCHAR(500);

-- ---------- Sources ----------
INSERT INTO source_officielle (intitule, url, organisme, date_consultation) VALUES
('Carte nationale d''identité : prix, procédure et délais (guide d''après le portail idcam.cm)',
 'https://infospratiques.cm/cni-cameroun/', 'DGSN (via infospratiques.cm)', DATE '2026-12-02'),
('Passeport camerounais : prix, procédure et délais (guide d''après le portail passcam.cm)',
 'https://infospratiques.cm/?p=40', 'DGSN (via infospratiques.cm)', DATE '2026-12-02'),
('Casier judiciaire, bulletin n°3 (guide d''après le ministère de la Justice)',
 'https://infospratiques.cm/?p=56', 'MINJUSTICE (via infospratiques.cm)', DATE '2026-12-02'),
('Centres de formalités de création d''entreprises (CFCE)',
 'https://minfi.gov.cm/en/business-creation-space-in-the-republic-of-cameroon/', 'MINFI', DATE '2026-12-02');

-- ---------- Procédures ----------
INSERT INTO procedure (titre_fr, titre_en, categorie, cout, delai_jours, lieu, date_maj, source_id,
                       mots_cles, remarque_fr, remarque_en)
SELECT v.titre_fr, v.titre_en, v.categorie, v.cout, v.delai, v.lieu, DATE '2026-12-02', s.id,
       v.mots_cles, v.remarque_fr, v.remarque_en
FROM (VALUES
  ('Carte nationale d''identité : première demande', 'National identity card: first application', 'IDENTITE',
   10000.00, 2, 'Pré-enrôlement sur idcam.cm, puis enrôlement dans le centre choisi',
   'cni carte nationale identite identity card id premiere nouvelle obtenir',
   'Le timbre de 10 000 FCFA se paie en ligne sur idcam.cm (MTN MoMo ou Orange Money). Prévoir aussi environ 3 500 FCFA pour le certificat de nationalité et 2 000 FCFA pour la copie certifiée de l''acte de naissance.',
   'The 10,000 FCFA stamp is paid online on idcam.cm (MTN MoMo or Orange Money). Also allow about 3,500 FCFA for the nationality certificate and 2,000 FCFA for the certified copy of the birth certificate.',
   'DGSN (via infospratiques.cm)', 'Carte nationale'),
  ('Carte nationale d''identité : renouvellement', 'National identity card: renewal', 'IDENTITE',
   10000.00, 2, 'Pré-enrôlement sur idcam.cm, puis enrôlement dans le centre choisi',
   'cni carte nationale identite identity card id renouvellement renouveler renewal renew expiree perimee expired',
   'Seul le timbre de 10 000 FCFA est payé en ligne sur idcam.cm.',
   'Only the 10,000 FCFA stamp is paid online on idcam.cm.',
   'DGSN (via infospratiques.cm)', 'Carte nationale'),
  ('Carte nationale d''identité : duplicata après perte', 'National identity card: replacement after loss', 'IDENTITE',
   NULL, 2, 'Pré-enrôlement sur idcam.cm, puis enrôlement dans le centre choisi',
   'cni carte nationale identite identity card id perte perdue volee vol duplicata lost stolen replacement',
   'Le montant du duplicata n''est pas confirmé : vérifiez-le sur idcam.cm avant de payer.',
   'The replacement fee is not confirmed: check it on idcam.cm before paying.',
   'DGSN (via infospratiques.cm)', 'Carte nationale'),
  ('Passeport biométrique', 'Biometric passport', 'IDENTITE',
   110000.00, 2, 'Pré-enrôlement sur passcam.cm, puis CNPP de Yaoundé ou police de l''immigration du chef-lieu de région',
   'passeport passport voyage voyager travel biometrique etranger abroad',
   'Montant confirmé par le ministère des Finances selon la source. Des articles de presse de janvier 2026 évoquent 155 000 FCFA (loi de finances 2026) : vérifiez le montant affiché sur passcam.cm avant de payer.',
   'Amount confirmed by the Ministry of Finance according to the source. Press articles from January 2026 mention 155,000 FCFA (2026 finance law): check the amount shown on passcam.cm before paying.',
   'DGSN (via infospratiques.cm)', 'Passeport'),
  ('Extrait de casier judiciaire (bulletin n°3)', 'Criminal record certificate (bulletin no. 3)', 'JUSTICE',
   2100.00, 1, 'Greffe du tribunal de première instance du lieu de naissance',
   'casier judiciaire bulletin criminal record police certificate extrait antecedents',
   'Valable 3 mois. Seule la personne concernée peut le retirer. En période d''affluence, comptez 48 à 72 heures.',
   'Valid for 3 months. Only the person concerned can collect it. At busy times, allow 48 to 72 hours.',
   'MINJUSTICE (via infospratiques.cm)', 'Casier'),
  ('Création d''une entreprise individuelle', 'Registering a sole proprietorship', 'CREATION_ENTREPRISE',
   41500.00, 3, 'Centre de formalités de création d''entreprises (CFCE) de la région d''activité',
   'entreprise individuelle etablissement commerce creer creation business sole proprietorship cfce registre commerce',
   'Le CFCE remet l''immatriculation, la carte de contribuable et l''attestation de création.',
   'The CFCE issues the registration, the taxpayer card and the certificate of creation.',
   'MINFI', 'Centres'),
  ('Création d''une SARL', 'Registering a limited liability company (SARL)', 'CREATION_ENTREPRISE',
   41500.00, 3, 'Centre de formalités de création d''entreprises (CFCE) de la région d''activité',
   'sarl societe responsabilite limitee entreprise creer creation company limited liability cfce statuts associes',
   'S''ajoutent 13 125 FCFA de publication légale et un droit de timbre selon le nombre de pages des statuts.',
   'Add 13,125 FCFA for legal publication and a stamp duty depending on the number of pages of the statutes.',
   'MINFI', 'Centres')
) AS v(titre_fr, titre_en, categorie, cout, delai, lieu, mots_cles, remarque_fr, remarque_en, organisme, debut_intitule)
JOIN source_officielle s ON s.organisme = v.organisme AND s.intitule LIKE v.debut_intitule || '%';

-- ---------- Pièces justificatives ----------
INSERT INTO piece_justificative (libelle_fr, libelle_en, obligatoire, ordre, procedure_id)
SELECT v.fr, v.en, v.obligatoire, v.ordre, p.id
FROM (VALUES
  ('Carte nationale d''identité : première demande', 'Certificat de nationalité', 'Nationality certificate', TRUE, 1),
  ('Carte nationale d''identité : première demande', 'Copie certifiée de l''acte de naissance', 'Certified copy of the birth certificate', TRUE, 2),
  ('Carte nationale d''identité : première demande', 'Acte de mariage (femmes mariées)', 'Marriage certificate (married women)', FALSE, 3),
  ('Carte nationale d''identité : première demande', 'Justificatif d''emploi, pour faire figurer la profession', 'Proof of employment, to show the profession', FALSE, 4),

  ('Carte nationale d''identité : renouvellement', 'Ancienne carte nationale d''identité', 'Old national identity card', TRUE, 1),
  ('Carte nationale d''identité : renouvellement', 'Photocopie de l''acte de naissance', 'Photocopy of the birth certificate', TRUE, 2),
  ('Carte nationale d''identité : renouvellement', 'Acte de mariage (femmes mariées)', 'Marriage certificate (married women)', FALSE, 3),
  ('Carte nationale d''identité : renouvellement', 'Justificatif d''emploi, pour faire figurer la profession', 'Proof of employment, to show the profession', FALSE, 4),

  ('Carte nationale d''identité : duplicata après perte', 'Attestation de déclaration de perte (commissariat ou gendarmerie)', 'Loss report certificate (police or gendarmerie)', TRUE, 1),
  ('Carte nationale d''identité : duplicata après perte', 'Copie certifiée de l''acte de naissance', 'Certified copy of the birth certificate', TRUE, 2),
  ('Carte nationale d''identité : duplicata après perte', 'Photocopie de la carte perdue, si vous en avez une', 'Photocopy of the lost card, if you have one', FALSE, 3),

  ('Passeport biométrique', 'Copie certifiée de la carte nationale d''identité', 'Certified copy of the national identity card', TRUE, 1),
  ('Passeport biométrique', 'Copie certifiée de l''acte de naissance (de préférence de moins de 3 mois)', 'Certified copy of the birth certificate (preferably less than 3 months old)', TRUE, 2),
  ('Passeport biométrique', 'Acte de mariage, pour ajouter le nom de l''époux', 'Marriage certificate, to add the spouse''s name', FALSE, 3),
  ('Passeport biométrique', 'Justificatif professionnel, pour faire figurer la profession', 'Proof of profession, to show the profession', FALSE, 4),
  ('Passeport biométrique', 'Attestation de conformité fiscale, si elle vous est demandée', 'Tax compliance certificate, if requested', FALSE, 5),

  ('Extrait de casier judiciaire (bulletin n°3)', 'Photocopie de la carte nationale d''identité ou de l''acte de naissance', 'Photocopy of the national identity card or birth certificate', TRUE, 1),
  ('Extrait de casier judiciaire (bulletin n°3)', 'Demande timbrée (1 000 FCFA) adressée au président du tribunal', 'Stamped application (1,000 FCFA) addressed to the court president', TRUE, 2),
  ('Extrait de casier judiciaire (bulletin n°3)', 'Timbre fiscal de 1 000 FCFA', '1,000 FCFA tax stamp', TRUE, 3),

  ('Création d''une entreprise individuelle', '2 photocopies de la CNI ou de l''acte de naissance (étrangers : passeport ou titre de séjour)', '2 photocopies of the ID card or birth certificate (foreigners: passport or residence permit)', TRUE, 1),
  ('Création d''une entreprise individuelle', 'Photocopie de l''acte de mariage, si vous êtes marié(e)', 'Photocopy of the marriage certificate, if married', FALSE, 2),
  ('Création d''une entreprise individuelle', 'Extrait de casier judiciaire, ou déclaration sur l''honneur remplie à l''accueil', 'Criminal record certificate, or a sworn statement completed at reception', TRUE, 3),
  ('Création d''une entreprise individuelle', 'Plan de localisation de l''entreprise', 'Location map of the business', TRUE, 4),
  ('Création d''une entreprise individuelle', 'Une chemise cartonnée', 'A cardboard folder', TRUE, 5),

  ('Création d''une SARL', 'Statuts de la société (5 exemplaires + 1 par associé)', 'Company statutes (5 copies + 1 per shareholder)', TRUE, 1),
  ('Création d''une SARL', 'Déclarations de régularité et de conformité (5 exemplaires + 1 par associé)', 'Declarations of lawfulness and conformity (5 copies + 1 per shareholder)', TRUE, 2),
  ('Création d''une SARL', 'Extraits de casier judiciaire de chaque associé et du gérant, ou déclarations sur l''honneur', 'Criminal record certificates of each shareholder and the manager, or sworn statements', TRUE, 3),
  ('Création d''une SARL', 'Photocopie de la CNI de chaque associé (2 pour le gérant associé)', 'Photocopy of each shareholder''s ID card (2 for a shareholder-manager)', TRUE, 4),
  ('Création d''une SARL', 'Plan de localisation de la société', 'Location map of the company', TRUE, 5),
  ('Création d''une SARL', 'Boîte postale et numéro de téléphone', 'Post office box and telephone number', TRUE, 6)
) AS v(titre, fr, en, obligatoire, ordre)
JOIN procedure p ON p.titre_fr = v.titre;
