import { useState, type FormEvent } from 'react'
import { connecter, connecterAvecGoogle, ErreurApi, type Role } from '../api/client'
import BoutonGoogle from '../components/BoutonGoogle'
import ChampMotDePasse from '../components/ChampMotDePasse'
import FinaliserCompteGoogle from '../components/FinaliserCompteGoogle'
import Separateur from '../components/Separateur'
import type { Langue, Textes } from '../i18n'
import { messageErreurGoogle, messageErreurServeur } from '../utils/formulaires'
import { lireApercuGoogle, type ApercuGoogle } from '../utils/jetonGoogle'

interface Props {
  t: Textes
  langue: Langue
  sombre: boolean
  /** Identifiant client Google ; sans lui, le bouton Google n'est pas affiché. */
  googleClientId: string | null
  onConnecte: (role: Role) => void
  onAllerInscription: () => void
}

/**
 * CU-02 : se connecter par e-mail et mot de passe, ou en un clic avec Google.
 * Avec Google, un compte existant est connecté directement ; sinon on le crée sur place,
 * à partir des informations du compte Google (il ne reste qu'à choisir le type et consentir).
 */
export default function Connexion({ t, langue, sombre, googleClientId, onConnecte, onAllerInscription }: Props) {
  const [email, setEmail] = useState('')
  const [motDePasse, setMotDePasse] = useState('')
  const [erreur, setErreur] = useState<string | null>(null)
  const [envoi, setEnvoi] = useState(false)
  // Première connexion avec Google : jeton et informations du compte en attente de création.
  const [nouveauGoogle, setNouveauGoogle] = useState<{ jeton: string; apercu: ApercuGoogle } | null>(null)

  async function soumettre(e: FormEvent) {
    e.preventDefault()
    setErreur(null)
    if (motDePasse === '') return
    setEnvoi(true)
    try {
      const reponse = await connecter(email.trim(), motDePasse)
      onConnecte(reponse.role)
    } catch (err) {
      setErreur(messageErreurServeur(err, t))
    } finally {
      setEnvoi(false)
    }
  }

  async function avecGoogle(jetonGoogle: string) {
    setErreur(null)
    setEnvoi(true)
    try {
      const reponse = await connecterAvecGoogle(jetonGoogle)
      onConnecte(reponse.role)
    } catch (err) {
      const apercu = lireApercuGoogle(jetonGoogle)
      if (err instanceof ErreurApi && err.statut === 404 && apercu) {
        setNouveauGoogle({ jeton: jetonGoogle, apercu })
      } else {
        setErreur(messageErreurGoogle(err, t))
      }
    } finally {
      setEnvoi(false)
    }
  }

  return (
    <section className="flex flex-1 items-start justify-center overflow-y-auto px-4 py-12">
      <div className="w-full max-w-md rounded-2xl border border-bord bg-surface p-6 shadow-sm">
        {nouveauGoogle ? (
          <FinaliserCompteGoogle
            t={t}
            langue={langue}
            jetonGoogle={nouveauGoogle.jeton}
            apercu={nouveauGoogle.apercu}
            onCree={onConnecte}
            onAnnuler={() => setNouveauGoogle(null)}
          />
        ) : (
          <form onSubmit={soumettre} className="flex flex-col gap-4">
            <h1 className="text-xl font-semibold">{t.connexion}</h1>

            {googleClientId && (
              <>
                <BoutonGoogle
                  clientId={googleClientId}
                  langue={langue}
                  sombre={sombre}
                  texte="continue_with"
                  onJeton={avecGoogle}
                  onIndisponible={() => setErreur(t.erreurs.googleIndisponible)}
                />
                <Separateur texte={t.ouAvecEmail} />
              </>
            )}

            <label className="flex flex-col gap-1 text-sm">
              {t.email}
              <input
                type="email"
                autoComplete="email"
                required
                value={email}
                onChange={(e) => setEmail(e.target.value)}
                className="rounded-lg border border-bord bg-surface px-3 py-2 outline-none focus:border-vert"
              />
            </label>
            <label className="flex flex-col gap-1 text-sm">
              {t.motDePasse}
              <ChampMotDePasse t={t} valeur={motDePasse} onChange={setMotDePasse} autoComplete="current-password" />
            </label>
            {erreur && (
              <p role="alert" className="rounded-lg bg-rouge-clair px-3 py-2 text-sm text-rouge-texte">
                {erreur}
              </p>
            )}
            <button
              type="submit"
              disabled={envoi}
              className="rounded-xl bg-vert py-3 font-semibold text-white hover:bg-vert-fonce disabled:opacity-60"
            >
              {envoi ? t.envoiEnCours : t.seConnecter}
            </button>
            <p className="text-center text-sm text-texte-doux">
              {t.pasDeCompte}{' '}
              <button type="button" onClick={onAllerInscription} className="font-semibold text-vert hover:underline">
                {t.creerCompte}
              </button>
            </p>
          </form>
        )}
      </div>
    </section>
  )
}
