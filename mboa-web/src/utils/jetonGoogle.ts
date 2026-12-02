/** Ce que l'interface affiche du compte Google avant de créer le compte Mboa Gouvia. */
export interface ApercuGoogle {
  email: string
  nom: string
  photo: string | null
}

/**
 * Lit le nom, l'e-mail et la photo dans le jeton Google, uniquement pour les AFFICHER.
 * Aucune décision n'est prise ici : c'est le serveur qui vérifie la signature du jeton.
 */
export function lireApercuGoogle(jeton: string): ApercuGoogle | null {
  try {
    const partie = jeton.split('.')[1]
    if (!partie) return null
    const base64 = partie.replace(/-/g, '+').replace(/_/g, '/').padEnd(Math.ceil(partie.length / 4) * 4, '=')
    const octets = Uint8Array.from(atob(base64), (c) => c.charCodeAt(0))
    const donnees = JSON.parse(new TextDecoder().decode(octets)) as Record<string, unknown>
    if (typeof donnees.email !== 'string') return null
    return {
      email: donnees.email,
      nom: typeof donnees.name === 'string' ? donnees.name : donnees.email.split('@')[0],
      photo: typeof donnees.picture === 'string' ? donnees.picture : null,
    }
  } catch {
    return null
  }
}
