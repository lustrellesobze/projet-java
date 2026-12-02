import { useState } from 'react'
import { connecterAvecGoogle, type Role, type TypeCompte } from '../api/client'
import type { Langue, Textes } from '../i18n'
import { messageErreurGoogle } from '../utils/formulaires'
import type { ApercuGoogle } from '../utils/jetonGoogle'
import ChoixTypeCompte from './ChoixTypeCompte'

interface Props {
  t: Textes
  langue: Langue
  /** Jeton Google reçu au clic sur le bouton ; il reste valable une heure. */
  jetonGoogle: string
  apercu: ApercuGoogle
  onCree: (role: Role) => void
  onAnnuler: () => void
}

/**
 * Première connexion avec Google : le nom, l'e-mail et la photo viennent déjà du compte Google.
 * Il ne reste que deux choix à faire : le type de compte et le consentement (loi n° 2024/017).
 */
export default function FinaliserCompteGoogle({ t, langue, jetonGoogle, apercu, onCree, onAnnuler }: Props) {
  const [typeCompte, setTypeCompte] = useState<TypeCompte>('CITOYEN')
  const [consentement, setConsentement] = useState(false)
  const [erreur, setErreur] = useState<string | null>(null)
  const [envoi, setEnvoi] = useState(false)

  async function creer() {
    setErreur(null)
    if (!consentement) {
      setErreur(t.erreursChamps.consentementManquant)
      return
    }
    setEnvoi(true)
    try {
      const reponse = await connecterAvecGoogle(jetonGoogle, { typeCompte, langue, consentement: true })
      onCree(reponse.role)
    } catch (err) {
      setErreur(messageErreurGoogle(err, t))
    } finally {
      setEnvoi(false)
    }
  }

  return (
    <div className="flex flex-col gap-4">
      <div>
        <h1 className="text-xl font-semibold">{t.finaliserTitre}</h1>
        <p className="mt-1 text-sm text-texte-doux">{t.finaliserSousTitre}</p>
      </div>

      <div className="flex items-center gap-3 rounded-xl border border-bord p-3">
        {apercu.photo ? (
          <img src={apercu.photo} alt="" referrerPolicy="no-referrer" className="h-11 w-11 rounded-full object-cover" />
        ) : (
          <span className="grid h-11 w-11 place-items-center rounded-full bg-vert-clair font-semibold text-vert">
            {apercu.nom.charAt(0).toUpperCase()}
          </span>
        )}
        <div className="min-w-0">
          <p className="truncate font-medium">{apercu.nom}</p>
          <p className="truncate text-sm text-texte-doux">{apercu.email}</p>
        </div>
      </div>

      <ChoixTypeCompte t={t} valeur={typeCompte} onChange={setTypeCompte} />

      <label className="flex items-start gap-3 text-sm">
        <input
          type="checkbox"
          checked={consentement}
          onChange={(e) => setConsentement(e.target.checked)}
          className="mt-0.5 h-4 w-4 shrink-0 accent-[var(--color-vert)]"
        />
        <span>{t.consentement}</span>
      </label>

      {erreur && (
        <p role="alert" className="rounded-lg bg-rouge-clair px-3 py-2 text-sm text-rouge-texte">
          {erreur}
        </p>
      )}

      <button
        type="button"
        onClick={creer}
        disabled={envoi}
        className="rounded-xl bg-vert py-3 font-semibold text-white hover:bg-vert-fonce disabled:opacity-60"
      >
        {envoi ? t.envoiEnCours : t.finaliserBouton}
      </button>
      <button type="button" onClick={onAnnuler} className="text-sm text-texte-doux hover:text-texte">
        {t.annuler}
      </button>
    </div>
  )
}
