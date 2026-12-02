import { useEffect, useRef, useState } from 'react'
import type { Langue } from '../i18n'

/**
 * Bouton officiel « Se connecter avec Google » (Google Identity Services).
 * Google affiche lui-même son logo et ses couleurs, conformément à sa charte.
 * Après le choix du compte, Google renvoie un jeton d'identité signé (JWT) :
 * on le transmet au serveur, qui le vérifie avant toute connexion.
 */

interface ReponseGoogle {
  credential: string
}

interface GoogleIdentite {
  accounts: {
    id: {
      initialize: (options: {
        client_id: string
        callback: (reponse: ReponseGoogle) => void
        ux_mode?: 'popup' | 'redirect'
        context?: 'signin' | 'signup' | 'use'
      }) => void
      renderButton: (parent: HTMLElement, options: Record<string, unknown>) => void
    }
  }
}

declare global {
  interface Window {
    google?: GoogleIdentite
  }
}

const SCRIPT_GOOGLE = 'https://accounts.google.com/gsi/client'
let chargement: Promise<GoogleIdentite> | null = null

/** Charge le script de Google une seule fois pour toute l'application. */
function chargerGoogle(): Promise<GoogleIdentite> {
  if (window.google) return Promise.resolve(window.google)
  if (!chargement) {
    chargement = new Promise((resoudre, rejeter) => {
      const script = document.createElement('script')
      script.src = SCRIPT_GOOGLE
      script.async = true
      script.onload = () => (window.google ? resoudre(window.google) : rejeter(new Error('Google indisponible')))
      script.onerror = () => {
        chargement = null
        rejeter(new Error('Google indisponible'))
      }
      document.head.appendChild(script)
    })
  }
  return chargement
}

interface Props {
  clientId: string
  langue: Langue
  sombre: boolean
  /** « continue_with » : Continuer avec Google ; « signup_with » : S'inscrire avec Google. */
  texte: 'continue_with' | 'signup_with'
  onJeton: (jetonGoogle: string) => void
  /** Appelé si le script de Google ne se charge pas (pas de connexion Internet, par exemple). */
  onIndisponible: () => void
}

export default function BoutonGoogle({ clientId, langue, sombre, texte, onJeton, onIndisponible }: Props) {
  const conteneur = useRef<HTMLDivElement>(null)
  const [largeur, setLargeur] = useState(0)
  // On garde la dernière version des fonctions sans redessiner le bouton à chaque rendu.
  const rappels = useRef({ onJeton, onIndisponible })
  rappels.current = { onJeton, onIndisponible }

  // Le bouton Google a une largeur fixe en pixels : on prend celle du formulaire.
  useEffect(() => {
    const element = conteneur.current
    if (!element) return
    const observateur = new ResizeObserver(([entree]) => setLargeur(Math.round(entree.contentRect.width)))
    observateur.observe(element)
    return () => observateur.disconnect()
  }, [])

  useEffect(() => {
    if (largeur === 0) return
    let annule = false
    chargerGoogle()
      .then((google) => {
        if (annule || !conteneur.current) return
        google.accounts.id.initialize({
          client_id: clientId,
          callback: (reponse) => rappels.current.onJeton(reponse.credential),
          ux_mode: 'popup',
          context: texte === 'signup_with' ? 'signup' : 'signin',
        })
        conteneur.current.innerHTML = ''
        google.accounts.id.renderButton(conteneur.current, {
          type: 'standard',
          theme: sombre ? 'filled_black' : 'outline',
          size: 'large',
          text: texte,
          shape: 'rectangular',
          logo_alignment: 'center',
          width: Math.min(largeur, 400),
          locale: langue === 'EN' ? 'en' : 'fr',
        })
      })
      .catch(() => {
        if (!annule) rappels.current.onIndisponible()
      })
    return () => {
      annule = true
    }
  }, [clientId, langue, sombre, texte, largeur])

  return <div ref={conteneur} className="flex min-h-10 w-full justify-center" />
}
