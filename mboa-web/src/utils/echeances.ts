import type { Textes } from '../i18n'

/** Niveau d'urgence d'une échéance, pour la couleur de l'étiquette. */
export type Urgence = 'urgent' | 'proche' | 'lointaine'

/** Moins d'une semaine : urgent ; moins d'un mois : proche. */
export function urgence(joursRestants: number): Urgence {
  if (joursRestants <= 7) return 'urgent'
  if (joursRestants <= 30) return 'proche'
  return 'lointaine'
}

/** « Aujourd'hui », « Demain » ou « Dans 13 jours », dans la langue de l'interface. */
export function libelleJours(joursRestants: number, t: Textes): string {
  if (joursRestants <= 0) return t.aujourdhui
  if (joursRestants === 1) return t.demain
  return t.dansJours(joursRestants)
}

/** « 2026-12-15 » devient « 15 déc. 2026 » (ou « Dec 15, 2026 » en anglais), sans décalage de fuseau. */
export function dateLisible(dateIso: string, anglais: boolean): string {
  const [annee, mois, jour] = dateIso.split('-').map(Number)
  return new Date(annee, mois - 1, jour).toLocaleDateString(anglais ? 'en-GB' : 'fr-FR', {
    day: 'numeric',
    month: 'short',
    year: 'numeric',
  })
}
