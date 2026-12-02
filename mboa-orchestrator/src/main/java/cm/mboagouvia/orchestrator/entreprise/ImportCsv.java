package cm.mboagouvia.orchestrator.entreprise;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

/**
 * Lecture d'un fichier CSV d'employés : une ligne par employé, « nom;salaire;date d'embauche ».
 * Séparateur « ; » (ou « , » si la ligne n'a aucun « ; ») ; date au format JJ/MM/AAAA ou AAAA-MM-JJ, facultative ;
 * une première ligne d'en-tête (« nom;salaire;… ») est ignorée.
 */
public final class ImportCsv {

    /** Au-delà, on demande de découper le fichier. */
    static final int MAX_LIGNES = 500;

    public record LigneValide(int numero, String nom, BigDecimal salaire, LocalDate dateEmbauche) {
    }

    public record LigneRejetee(int numero, String raison) {
    }

    public record Resultat(List<LigneValide> valides, List<LigneRejetee> rejetees) {
    }

    private static final DateTimeFormatter FORMAT_FR = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private ImportCsv() {
    }

    /** « nom;salaire;… » ou « name;salary;… » ; un employé nommé « Nomo » n'est pas pris pour un en-tête. */
    private static boolean estEnTete(String ligne) {
        String premier = ligne.split("[;,]", -1)[0].strip().toLowerCase();
        return premier.equals("nom") || premier.equals("name");
    }

    public static Resultat lire(String contenu) {
        List<LigneValide> valides = new ArrayList<>();
        List<LigneRejetee> rejetees = new ArrayList<>();
        String[] lignes = (contenu == null ? "" : contenu.replace("﻿", "")).split("\\R");
        if (lignes.length > MAX_LIGNES + 1) {
            throw new IllegalArgumentException("Fichier trop long : " + MAX_LIGNES + " employés au maximum par import.");
        }
        for (int i = 0; i < lignes.length; i++) {
            String ligne = lignes[i].strip();
            int numero = i + 1;
            if (ligne.isEmpty() || (i == 0 && estEnTete(ligne))) {
                continue;
            }
            // « ; » d'abord (Excel en français) : la virgule peut alors servir dans les montants.
            String[] champs = ligne.split(ligne.contains(";") ? ";" : ",", -1);
            if (champs.length < 2) {
                rejetees.add(new LigneRejetee(numero, "il faut au moins le nom et le salaire"));
                continue;
            }
            String nom = champs[0].strip();
            if (nom.isEmpty()) {
                rejetees.add(new LigneRejetee(numero, "nom manquant"));
                continue;
            }
            BigDecimal salaire;
            try {
                salaire = lireMontant(champs[1]);
            } catch (NumberFormatException e) {
                rejetees.add(new LigneRejetee(numero, "salaire illisible : « " + champs[1].strip() + " »"));
                continue;
            }
            if (salaire.signum() <= 0) {
                rejetees.add(new LigneRejetee(numero, "le salaire doit être supérieur à 0"));
                continue;
            }
            LocalDate date = null;
            if (champs.length > 2 && !champs[2].isBlank()) {
                try {
                    String texte = champs[2].strip();
                    date = texte.contains("/") ? LocalDate.parse(texte, FORMAT_FR) : LocalDate.parse(texte);
                } catch (DateTimeParseException e) {
                    rejetees.add(new LigneRejetee(numero, "date illisible : « " + champs[2].strip() + " »"));
                    continue;
                }
            }
            valides.add(new LigneValide(numero, nom, salaire, date));
        }
        return new Resultat(valides, rejetees);
    }

    /** « 180 000 », « 180.000,50 » ou « 180,000 » : virgule décimale si 1 ou 2 chiffres la suivent. */
    static BigDecimal lireMontant(String texte) {
        String m = texte.replaceAll("[\\s\\u00A0\\u202F]", "");
        if (m.matches(".*,\\d{1,2}")) {
            m = m.replace(".", "").replace(',', '.');
        } else {
            m = m.replace(",", "");
        }
        return new BigDecimal(m);
    }
}
