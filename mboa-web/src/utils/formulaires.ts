import { ErreurApi } from '../api/erreurs'
import type { Textes } from '../i18n'

export const LONGUEUR_MIN_MOT_DE_PASSE = 8

export interface ChampsInscription {
  nom: string
  email: string
  motDePasse: string
  confirmation: string
  consentement: boolean
}

/** Clés des messages d'erreur du formulaire d'inscription (traduits dans i18n.ts). */
export type ErreurChamp = 'nomVide' | 'emailInvalide' | 'motDePasseCourt' | 'confirmationDifferente' | 'consentementManquant'

const FORMAT_EMAIL = /^[^\s@]+@[^\s@]+\.[^\s@]+$/

/**
 * Vérifie le formulaire avant l'envoi, avec les mêmes règles que le serveur
 * (DemandeInscription : @NotBlank, @Email, @Size(min = 8), @AssertTrue).
 * Renvoie une erreur par champ ; un objet vide veut dire que tout est correct.
 */
export function verifierInscription(champs: ChampsInscription): Partial<Record<keyof ChampsInscription, ErreurChamp>> {
  const erreurs: Partial<Record<keyof ChampsInscription, ErreurChamp>> = {}
  if (champs.nom.trim() === '') erreurs.nom = 'nomVide'
  if (!FORMAT_EMAIL.test(champs.email.trim())) erreurs.email = 'emailInvalide'
  if (champs.motDePasse.length < LONGUEUR_MIN_MOT_DE_PASSE) erreurs.motDePasse = 'motDePasseCourt'
  if (champs.confirmation !== champs.motDePasse) erreurs.confirmation = 'confirmationDifferente'
  if (!champs.consentement) erreurs.consentement = 'consentementManquant'
  return erreurs
}

/**
 * Message après un échec de connexion avec Google. Un 401 ne veut pas dire « mauvais mot de passe » ici :
 * c'est le jeton Google qui a été refusé par le serveur.
 */
export function messageErreurGoogle(erreur: unknown, t: Textes): string {
  if (erreur instanceof ErreurApi && erreur.statut === 401) return t.erreurs.googleRefuse
  if (erreur instanceof ErreurApi && erreur.statut === 503) return t.erreurs.googleIndisponible
  return messageErreurServeur(erreur, t)
}

/**
 * Message à afficher après un échec d'appel au serveur, dans la langue de l'interface.
 * Les codes connus ont un texte traduit ; sinon on garde le message du serveur.
 */
export function messageErreurServeur(erreur: unknown, t: Textes): string {
  if (erreur instanceof ErreurApi) {
    switch (erreur.statut) {
      case 401:
        return t.erreurs.identifiantsInvalides
      case 409:
        return t.erreurs.emailDejaUtilise
      case 423:
        return t.erreurs.compteVerrouille
      case 429:
        return t.erreurs.tropDeDemandes
      default:
        if (erreur.statut >= 500) return t.erreurs.serveurIndisponible
        return erreur.message
    }
  }
  // fetch échoue sans réponse : serveur arrêté ou réseau coupé
  if (erreur instanceof TypeError) return t.erreurs.serveurIndisponible
  return t.erreurInattendue
}
