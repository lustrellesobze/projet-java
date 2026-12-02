// Client de l'API REST de l'orchestrateur. Le jeton JWT est gardé pour la session du navigateur.
import type { Langue } from '../i18n'
import { ErreurApi } from './erreurs'

const BASE = import.meta.env.VITE_API_URL ?? ''

export type { Langue }
export { ErreurApi }
export type Role = 'CITOYEN' | 'REPRESENTANT' | 'ADMIN'

export interface ReponseConnexion {
  jeton: string
  role: Role
  langue: Langue
  theme: 'CLAIR' | 'SOMBRE'
  tailleTexte: number
  /** Nom affiché dans l'en-tête. */
  nom: string
  /** Photo de profil Google ; absente pour une connexion par mot de passe. */
  photo: string | null
}

/** Ce que l'en-tête affiche pour l'usager connecté. */
export interface Profil {
  nom: string
  photo: string | null
}

/** Un appel d'outil MCP fait pour produire une réponse. */
export interface OutilExecute {
  nom: string
  parametres: string
  dureeMs: number
  succes: boolean
}

/** conversationId et titre sont nuls pour un visiteur : rien n'est enregistré. */
export interface ReponseAssistant {
  texte: string
  conversationId: number | null
  titre: string | null
  outils: OutilExecute[]
  /** Réponse enregistrée, sur laquelle l'usager connecté peut donner son avis ; null pour un visiteur. */
  messageId: number | null
}

export interface ResumeConversation {
  id: number
  titre: string
  dateMaj: string
}

export interface MessageAffiche {
  id: number
  role: 'USER' | 'ASSISTANT'
  contenu: string
  horodatage: string
  /** true : 👍, false : 👎, null : pas d'avis. */
  avis: boolean | null
}

/** Message déjà affiché, renvoyé au serveur par un visiteur pour que l'IA garde le fil. */
export interface MessagePrecedent {
  role: 'USER' | 'ASSISTANT'
  contenu: string
}

export interface Statut {
  serveurMcp: boolean
  nombreOutils: number
  /** Identifiant client Google (public) ; absent si la connexion Google n'est pas configurée. */
  googleClientId?: string | null
}

let jeton: string | null = sessionStorage.getItem('mboa-jeton')
let role: Role | null = sessionStorage.getItem('mboa-role') as Role | null

export function estConnecte(): boolean {
  return jeton !== null
}

export function roleConnecte(): Role | null {
  return role
}

/** Nom et photo de l'usager connecté, gardés pour la durée de l'onglet. */
export function lireProfil(): Profil | null {
  try {
    const brut = sessionStorage.getItem('mboa-profil')
    return brut ? (JSON.parse(brut) as Profil) : null
  } catch {
    return null
  }
}

export function deconnecter(): void {
  jeton = null
  role = null
  sessionStorage.removeItem('mboa-jeton')
  sessionStorage.removeItem('mboa-role')
  sessionStorage.removeItem('mboa-profil')
}

async function appeler<T>(methode: 'GET' | 'POST' | 'PUT' | 'PATCH' | 'DELETE', chemin: string, corps?: unknown): Promise<T> {
  const entetes: Record<string, string> = {}
  if (corps !== undefined) entetes['Content-Type'] = 'application/json'
  if (jeton) entetes.Authorization = `Bearer ${jeton}`

  const reponse = await fetch(`${BASE}${chemin}`, {
    method: methode,
    headers: entetes,
    body: corps === undefined ? undefined : JSON.stringify(corps),
  })
  if (!reponse.ok) {
    const probleme = await reponse.json().catch(() => null)
    throw new ErreurApi(reponse.status, probleme?.detail ?? `Erreur ${reponse.status}`)
  }
  if (reponse.status === 204) return undefined as T
  return reponse.json() as Promise<T>
}

/** Garde le jeton et le rôle pour la durée de l'onglet (effacés à sa fermeture). */
function ouvrirSession(resultat: ReponseConnexion): ReponseConnexion {
  jeton = resultat.jeton
  role = resultat.role
  sessionStorage.setItem('mboa-jeton', resultat.jeton)
  sessionStorage.setItem('mboa-role', resultat.role)
  sessionStorage.setItem('mboa-profil', JSON.stringify({ nom: resultat.nom, photo: resultat.photo }))
  derniereConnexion = { langue: resultat.langue, theme: resultat.theme, tailleTexte: resultat.tailleTexte }
  return resultat
}

/** Préférences du compte reçues à la dernière connexion, à appliquer une seule fois. */
let derniereConnexion: Preferences | null = null

export function prendrePreferencesDuCompte(): Preferences | null {
  const preferences = derniereConnexion
  derniereConnexion = null
  return preferences
}

/** Préférences d'affichage enregistrées dans le compte (CU-15). */
export interface Preferences {
  langue: Langue
  theme: 'CLAIR' | 'SOMBRE'
  tailleTexte: number
}

/** Envoie au serveur la ou les préférences modifiées ; les autres restent inchangées. */
export function enregistrerPreferences(modifiees: Partial<Preferences>): Promise<Preferences> {
  return appeler<Preferences>('PATCH', '/api/compte/preferences', modifiees)
}

export async function connecter(email: string, motDePasse: string): Promise<ReponseConnexion> {
  return ouvrirSession(await appeler<ReponseConnexion>('POST', '/api/auth/connexion', { email, motDePasse }))
}

export type TypeCompte = 'CITOYEN' | 'ENTREPRISE'

export interface DemandeInscription {
  typeCompte: TypeCompte
  nom: string
  email: string
  motDePasse: string
  langue: Langue
  consentement: boolean
}

/**
 * Connexion avec Google : le jeton d'identité fourni par le bouton Google est vérifié par le serveur.
 * Sans type de compte, c'est une connexion (le compte doit exister) ; avec le type et le consentement,
 * le compte est créé s'il n'existe pas encore.
 */
export async function connecterAvecGoogle(
  jetonGoogle: string,
  inscription?: { typeCompte: TypeCompte; langue: Langue; consentement: boolean },
): Promise<ReponseConnexion> {
  return ouvrirSession(
    await appeler<ReponseConnexion>('POST', '/api/auth/google', { jeton: jetonGoogle, ...inscription }),
  )
}

/** CU-01 : crée le compte ; le serveur renvoie directement un jeton, l'usager est donc connecté. */
export async function inscrire(demande: DemandeInscription): Promise<ReponseConnexion> {
  return ouvrirSession(await appeler<ReponseConnexion>('POST', '/api/auth/inscription', demande))
}

/**
 * Sans conversationId, le serveur démarre une nouvelle conversation.
 * historique : seulement pour un visiteur (un usager connecté a son historique en base).
 */
export function poserQuestion(
  question: string,
  langue: Langue,
  conversationId: number | null,
  historique: MessagePrecedent[] = [],
): Promise<ReponseAssistant> {
  return appeler<ReponseAssistant>('POST', '/api/assistant/questions', {
    question,
    langue,
    conversationId,
    historique,
  })
}

export function listerConversations(): Promise<ResumeConversation[]> {
  return appeler<ResumeConversation[]>('GET', '/api/conversations')
}

export function lireConversation(id: number): Promise<MessageAffiche[]> {
  return appeler<MessageAffiche[]>('GET', `/api/conversations/${id}/messages`)
}

export function supprimerConversation(id: number): Promise<void> {
  return appeler<void>('DELETE', `/api/conversations/${id}`)
}

/** « Cette réponse vous a aidé ? » : true (👍), false (👎) ou null pour retirer son avis. */
export function donnerAvis(messageId: number, utile: boolean | null): Promise<{ utile: boolean | null }> {
  return appeler('PUT', `/api/conversations/messages/${messageId}/avis`, { utile })
}

/** Public d'une échéance ; « TOUS » pour tout afficher. */
export type PublicEcheance = 'TOUS' | 'PARTICULIER' | 'ENTREPRISE' | 'ENTREPRISE_REEL' | 'ENTREPRISE_SIMPLIFIE'

export interface EcheanceAVenir {
  libelle: string
  /** Date au format AAAA-MM-JJ. */
  date: string
  joursRestants: number
  periodicite: 'MENSUELLE' | 'TRIMESTRIELLE' | 'ANNUELLE'
  concerne: PublicEcheance
  source: string
  urlSource: string | null
}

/** CU-09 : prochaines échéances, triées de la plus proche à la plus lointaine. */
export function lireEcheances(pour: PublicEcheance, langue: Langue): Promise<EcheanceAVenir[]> {
  return appeler<EcheanceAVenir[]>('GET', `/api/echeances?pour=${pour}&langue=${langue}`)
}

export function lireStatut(): Promise<Statut> {
  return appeler<Statut>('GET', '/api/statut')
}

// ---------- Mon entreprise (CU-18, CU-19 : comptes entreprise seulement) ----------

export type RegimeFiscal = 'REEL' | 'SIMPLIFIE' | 'LIBERATOIRE'

export interface InfosEntreprise {
  id: number
  raisonSociale: string
  niu: string
  regimeFiscal: RegimeFiscal
  ville: string | null
}

export interface DemandeEntreprise {
  raisonSociale: string
  niu: string
  regimeFiscal: RegimeFiscal
  ville: string
}

export interface Employe {
  id: number
  nom: string
  salaireBrutMensuel: number
  /** AAAA-MM-JJ ; facultative. */
  dateEmbauche: string | null
  actif: boolean
}

export interface DemandeEmploye {
  nom: string
  salaireBrutMensuel: number
  dateEmbauche: string | null
  actif?: boolean
}

export interface ResultatImport {
  importes: number
  rejetees: { numero: number; raison: string }[]
}

/** null tant que l'entreprise n'a pas été renseignée (réponse 204). */
export async function lireEntreprise(): Promise<InfosEntreprise | null> {
  return (await appeler<InfosEntreprise | undefined>('GET', '/api/entreprise')) ?? null
}

export function enregistrerEntreprise(demande: DemandeEntreprise): Promise<InfosEntreprise> {
  return appeler('PUT', '/api/entreprise', demande)
}

export function listerEmployes(): Promise<Employe[]> {
  return appeler('GET', '/api/entreprise/employes')
}

export function ajouterEmploye(demande: DemandeEmploye): Promise<Employe> {
  return appeler('POST', '/api/entreprise/employes', demande)
}

export function modifierEmploye(id: number, demande: DemandeEmploye): Promise<Employe> {
  return appeler('PUT', `/api/entreprise/employes/${id}`, demande)
}

export function supprimerEmploye(id: number): Promise<void> {
  return appeler('DELETE', `/api/entreprise/employes/${id}`)
}

export function importerEmployes(contenu: string): Promise<ResultatImport> {
  return appeler('POST', '/api/entreprise/employes/import', { contenu })
}
