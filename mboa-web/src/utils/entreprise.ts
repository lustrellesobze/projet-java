import type { Employe } from '../api/client'

/** Même règle que le serveur (Entreprise.FORMAT_NIU) : une lettre, 12 chiffres, une lettre. */
const FORMAT_NIU = /^[A-Z]\d{12}[A-Z]$/

export function normaliserNiu(niu: string): string {
  return niu.trim().toUpperCase()
}

export function niuValide(niu: string): boolean {
  return FORMAT_NIU.test(normaliserNiu(niu))
}

/** « 180 000 », « 180000 » ou « 180 000,50 » deviennent un nombre ; null si illisible ou ≤ 0. */
export function lireSalaire(texte: string): number | null {
  const nettoye = texte.replace(/[\s  ]/g, '').replace(',', '.')
  if (!/^\d+(\.\d+)?$/.test(nettoye)) return null
  const valeur = Number(nettoye)
  return valeur > 0 ? valeur : null
}

/** Somme des salaires bruts des employés actifs. */
export function masseSalariale(employes: Employe[]): number {
  return employes.filter((e) => e.actif).reduce((total, e) => total + e.salaireBrutMensuel, 0)
}
