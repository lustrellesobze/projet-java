/** Tailles de texte proposées (en %), les mêmes que côté serveur (Utilisateur.TAILLES_TEXTE). */
export const TAILLES_TEXTE = [100, 112, 125] as const

/** Taille suivante au clic sur le bouton « Aa » : 100 → 112 → 125 → 100. */
export function tailleSuivante(actuelle: number): number {
  const index = TAILLES_TEXTE.indexOf(actuelle as (typeof TAILLES_TEXTE)[number])
  return TAILLES_TEXTE[(index + 1) % TAILLES_TEXTE.length]
}

/** Une valeur lue dans le navigateur ou reçue du serveur, ramenée à une taille proposée. */
export function tailleValide(valeur: unknown): number {
  const nombre = Number(valeur)
  return (TAILLES_TEXTE as readonly number[]).includes(nombre) ? nombre : 100
}
