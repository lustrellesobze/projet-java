package cm.mboagouvia.common.echeance;

/** Fréquence d'une échéance fiscale ou sociale. */
public enum Periodicite {
    MENSUELLE,
    /** Le jour limite tombe le mois qui suit chaque trimestre : janvier, avril, juillet et octobre. */
    TRIMESTRIELLE,
    /** Une fois par an, au mois indiqué. */
    ANNUELLE
}
