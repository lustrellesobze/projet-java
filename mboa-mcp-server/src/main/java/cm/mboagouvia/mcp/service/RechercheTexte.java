package cm.mboagouvia.mcp.service;

import java.text.Normalizer;
import java.util.Arrays;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Recherche simple par mots, sans accents ni majuscules :
 * « Quels papiers pour la carte d'identité ? » retrouve la procédure « CNI ».
 * Volontairement sans IA : le résultat est prévisible et testable.
 */
public final class RechercheTexte {

    /** Mots trop courants pour aider à choisir une procédure. */
    private static final Set<String> MOTS_VIDES = Set.of(
            "les", "des", "une", "pour", "que", "quels", "quelles", "quel", "quelle", "comment", "est", "faut",
            "papiers", "pieces", "documents", "dossier", "fournir", "faire", "avoir", "mon", "mes", "son", "ses",
            "dans", "avec", "sur", "qui", "quoi", "combien", "coute", "cout", "prix", "delai",
            "the", "for", "how", "what", "which", "need", "get", "my", "does", "cost", "much", "and");

    private RechercheTexte() {
    }

    /** « Carte d'Identité ! » donne « carte d identite ». */
    public static String normaliser(String texte) {
        if (texte == null) {
            return "";
        }
        String sansAccents = Normalizer.normalize(texte, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        return sansAccents.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", " ").strip();
    }

    /** Mots utiles de la question : au moins 3 lettres, hors mots vides (« cni » est gardé). */
    public static Set<String> motsUtiles(String question) {
        return Arrays.stream(normaliser(question).split(" "))
                .filter(mot -> mot.length() >= 3 && !MOTS_VIDES.contains(mot))
                .collect(Collectors.toSet());
    }

    /** Nombre de mots utiles de la question présents dans le texte indexé (0 : aucun rapport). */
    public static int score(String texteIndexe, Set<String> motsQuestion) {
        Set<String> motsTexte = Set.copyOf(Arrays.asList(normaliser(texteIndexe).split(" ")));
        return (int) motsQuestion.stream().filter(motsTexte::contains).count();
    }
}
