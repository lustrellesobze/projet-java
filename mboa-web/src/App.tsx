import { useEffect, useState } from 'react'
import {
  deconnecter,
  estConnecte,
  lireProfil,
  lireStatut,
  roleConnecte,
  enregistrerPreferences,
  prendrePreferencesDuCompte,
  type Preferences,
  type Profil,
  type Role,
  type Statut,
} from './api/client'
import EnTete from './components/EnTete'
import { textesPour, type Langue } from './i18n'
import { tailleSuivante, tailleValide } from './utils/taille'
import Assistant from './pages/Assistant'
import Accueil from './pages/Accueil'
import Connexion from './pages/Connexion'
import Echeancier from './pages/Echeancier'
import Inscription from './pages/Inscription'
import MonEntreprise from './pages/MonEntreprise'

type Page = 'accueil' | 'assistant' | 'connexion' | 'inscription' | 'echeancier' | 'entreprise'

// Préférences gardées dans le navigateur ; protégé si le stockage est indisponible.
function lirePreference(cle: string): string | null {
  try {
    return localStorage.getItem(cle)
  } catch {
    return null
  }
}
function ecrirePreference(cle: string, valeur: string) {
  try {
    localStorage.setItem(cle, valeur)
  } catch {
    // stockage indisponible : la préférence ne sera simplement pas retenue
  }
}

export default function App() {
  // Maquette 01 : un visiteur arrive sur la page d'accueil, un usager connecté directement dans l'assistant.
  const [page, setPage] = useState<Page>(estConnecte() ? 'assistant' : 'accueil')
  const [questionInitiale, setQuestionInitiale] = useState<string | null>(null)
  const [langue, setLangue] = useState<Langue>(lirePreference('mboa-langue') === 'EN' ? 'EN' : 'FR')
  const [sombre, setSombre] = useState(lirePreference('mboa-theme') === 'sombre')
  const [tailleTexte, setTailleTexte] = useState(tailleValide(lirePreference('mboa-taille')))
  const [role, setRole] = useState<Role | null>(estConnecte() ? roleConnecte() : null)
  const [profil, setProfil] = useState<Profil | null>(estConnecte() ? lireProfil() : null)
  const [statut, setStatut] = useState<Statut | null | 'chargement'>('chargement')
  const [menuOuvert, setMenuOuvert] = useState(false)
  const t = textesPour(langue)

  useEffect(() => {
    document.documentElement.classList.toggle('sombre', sombre)
    ecrirePreference('mboa-theme', sombre ? 'sombre' : 'clair')
  }, [sombre])

  useEffect(() => {
    document.documentElement.lang = langue === 'EN' ? 'en' : 'fr'
    ecrirePreference('mboa-langue', langue)
  }, [langue])

  // Toute l'interface est en « rem » : changer la taille de base agrandit tout le texte (accessibilité).
  useEffect(() => {
    document.documentElement.style.fontSize = `${tailleTexte}%`
    ecrirePreference('mboa-taille', String(tailleTexte))
  }, [tailleTexte])

  /** CU-15 : pour un usager connecté, chaque préférence modifiée est aussi enregistrée dans son compte. */
  function memoriser(modifiee: Partial<Preferences>) {
    if (role) enregistrerPreferences(modifiee).catch(() => undefined)
  }

  function changerLangue(l: Langue) {
    setLangue(l)
    memoriser({ langue: l })
  }

  function changerTheme() {
    const nouveau = !sombre
    setSombre(nouveau)
    memoriser({ theme: nouveau ? 'SOMBRE' : 'CLAIR' })
  }

  function changerTaille() {
    const nouvelle = tailleSuivante(tailleTexte)
    setTailleTexte(nouvelle)
    memoriser({ tailleTexte: nouvelle })
  }

  // État du serveur MCP, vérifié au démarrage puis toutes les 30 secondes.
  useEffect(() => {
    const verifier = () =>
      lireStatut()
        .then(setStatut)
        .catch(() => setStatut(null))
    verifier()
    const minuteur = setInterval(verifier, 30_000)
    return () => clearInterval(minuteur)
  }, [])

  const googleClientId = statut && statut !== 'chargement' ? (statut.googleClientId ?? null) : null

  // Après une connexion ou une inscription réussie, on revient à l'assistant.
  // Les préférences du compte s'appliquent : l'usager retrouve son affichage sur tous ses appareils.
  function entrer(r: Role) {
    setRole(r)
    setProfil(lireProfil())
    const preferences = prendrePreferencesDuCompte()
    if (preferences) {
      setLangue(preferences.langue)
      setSombre(preferences.theme === 'SOMBRE')
      setTailleTexte(tailleValide(preferences.tailleTexte))
    }
    setPage('assistant')
  }

  return (
    <div className="flex h-full flex-col">
      <EnTete
        t={t}
        langue={langue}
        onLangue={changerLangue}
        sombre={sombre}
        onTheme={changerTheme}
        tailleTexte={tailleTexte}
        onTailleTexte={changerTaille}
        statut={statut}
        role={role}
        profil={profil}
        onConnexion={() => setPage('connexion')}
        onDeconnexion={() => {
          deconnecter()
          setRole(null)
          setProfil(null)
          setPage('accueil')
        }}
        onMenu={() => setMenuOuvert(true)}
        afficherMenu={page === 'assistant'}
        onAccueil={() => setPage(role ? 'assistant' : 'accueil')}
      />
      {page === 'assistant' && (
        <Assistant
          t={t}
          langue={langue}
          connecte={role !== null}
          statut={statut}
          menuOuvert={menuOuvert}
          onFermerMenu={() => setMenuOuvert(false)}
          onEcheancier={() => setPage('echeancier')}
          onMonEntreprise={() => setPage('entreprise')}
          questionInitiale={questionInitiale}
          onQuestionInitialeEnvoyee={() => setQuestionInitiale(null)}
        />
      )}
      {page === 'accueil' && (
        <Accueil
          t={t}
          onDemander={(question) => {
            setQuestionInitiale(question)
            setPage('assistant')
          }}
        />
      )}
      {page === 'echeancier' && <Echeancier t={t} langue={langue} onRetour={() => setPage('assistant')} />}
      {page === 'entreprise' && (
        <MonEntreprise
          t={t}
          langue={langue}
          role={role}
          onRetour={() => setPage('assistant')}
          onConnexion={() => setPage('connexion')}
          onDemander={(question) => {
            setQuestionInitiale(question)
            setPage('assistant')
          }}
        />
      )}
      {page === 'connexion' && (
        <Connexion
          t={t}
          langue={langue}
          sombre={sombre}
          googleClientId={googleClientId}
          onConnecte={entrer}
          onAllerInscription={() => setPage('inscription')}
        />
      )}
      {page === 'inscription' && (
        <Inscription
          t={t}
          langue={langue}
          sombre={sombre}
          googleClientId={googleClientId}
          onInscrit={entrer}
          onAllerConnexion={() => setPage('connexion')}
        />
      )}
    </div>
  )
}
