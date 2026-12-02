import { useState, type FormEvent, type ReactNode } from 'react'
import { inscrire, type Role, type TypeCompte } from '../api/client'
import ChampMotDePasse from '../components/ChampMotDePasse'
import { IconeBatiment, IconeIdentite } from '../components/Icones'
import type { Langue, Textes } from '../i18n'
import { messageErreurServeur, verifierInscription, type ChampsInscription } from '../utils/formulaires'

interface Props {
  t: Textes
  langue: Langue
  onInscrit: (role: Role) => void
  onAllerConnexion: () => void
}

const STYLE_CHAMP = 'rounded-lg border bg-surface px-3 py-2 outline-none focus:border-vert'

/** CU-01 : créer un compte citoyen ou entreprise. L'usager est connecté dès la création. */
export default function Inscription({ t, langue, onInscrit, onAllerConnexion }: Props) {
  const [typeCompte, setTypeCompte] = useState<TypeCompte>('CITOYEN')
  const [champs, setChamps] = useState<ChampsInscription>({
    nom: '',
    email: '',
    motDePasse: '',
    confirmation: '',
    consentement: false,
  })
  const [voirMotDePasse, setVoirMotDePasse] = useState(false)
  // Les erreurs par champ ne s'affichent qu'après une première tentative d'envoi.
  const [tentative, setTentative] = useState(false)
  const [erreurServeur, setErreurServeur] = useState<string | null>(null)
  const [envoi, setEnvoi] = useState(false)

  const erreurs = tentative ? verifierInscription(champs) : {}

  function modifier<K extends keyof ChampsInscription>(cle: K, valeur: ChampsInscription[K]) {
    setChamps((c) => ({ ...c, [cle]: valeur }))
  }

  async function soumettre(e: FormEvent) {
    e.preventDefault()
    setTentative(true)
    setErreurServeur(null)
    if (Object.keys(verifierInscription(champs)).length > 0) return

    setEnvoi(true)
    try {
      const reponse = await inscrire({
        typeCompte,
        nom: champs.nom.trim(),
        email: champs.email.trim(),
        motDePasse: champs.motDePasse,
        langue,
        consentement: champs.consentement,
      })
      onInscrit(reponse.role)
    } catch (err) {
      setErreurServeur(messageErreurServeur(err, t))
    } finally {
      setEnvoi(false)
    }
  }

  return (
    <section className="flex flex-1 items-start justify-center overflow-y-auto px-4 py-10">
      <form
        onSubmit={soumettre}
        noValidate
        className="flex w-full max-w-lg flex-col gap-4 rounded-2xl border border-bord bg-surface p-6 shadow-sm"
      >
        <div>
          <h1 className="text-xl font-semibold">{t.inscription}</h1>
          <p className="mt-1 text-sm text-texte-doux">{t.inscriptionSousTitre}</p>
        </div>

        <fieldset className="flex flex-col gap-2">
          <legend className="mb-1 text-sm">{t.typeCompte}</legend>
          <div className="grid gap-3 sm:grid-cols-2">
            <ChoixType
              actif={typeCompte === 'CITOYEN'}
              onChoisir={() => setTypeCompte('CITOYEN')}
              icone={<IconeIdentite />}
              titre={t.typeCitoyen}
              aide={t.typeCitoyenAide}
            />
            <ChoixType
              actif={typeCompte === 'ENTREPRISE'}
              onChoisir={() => setTypeCompte('ENTREPRISE')}
              icone={<IconeBatiment />}
              titre={t.typeEntreprise}
              aide={t.typeEntrepriseAide}
            />
          </div>
        </fieldset>

        <Champ label={typeCompte === 'ENTREPRISE' ? t.nomEntreprise : t.nomComplet} erreur={erreurs.nom && t.erreursChamps[erreurs.nom]}>
          <input
            type="text"
            autoComplete="name"
            value={champs.nom}
            onChange={(e) => modifier('nom', e.target.value)}
            className={`${STYLE_CHAMP} ${erreurs.nom ? 'border-rouge-texte' : 'border-bord'}`}
          />
        </Champ>

        <Champ label={t.email} erreur={erreurs.email && t.erreursChamps[erreurs.email]}>
          <input
            type="email"
            autoComplete="email"
            value={champs.email}
            onChange={(e) => modifier('email', e.target.value)}
            className={`${STYLE_CHAMP} ${erreurs.email ? 'border-rouge-texte' : 'border-bord'}`}
          />
        </Champ>

        <Champ
          label={t.motDePasse}
          aide={t.aideMotDePasse}
          erreur={erreurs.motDePasse && t.erreursChamps[erreurs.motDePasse]}
        >
          <ChampMotDePasse
            t={t}
            valeur={champs.motDePasse}
            onChange={(v) => modifier('motDePasse', v)}
            autoComplete="new-password"
            enErreur={!!erreurs.motDePasse}
            visible={voirMotDePasse}
            onBasculer={() => setVoirMotDePasse((v) => !v)}
          />
        </Champ>

        <Champ label={t.confirmationMotDePasse} erreur={erreurs.confirmation && t.erreursChamps[erreurs.confirmation]}>
          <ChampMotDePasse
            t={t}
            valeur={champs.confirmation}
            onChange={(v) => modifier('confirmation', v)}
            autoComplete="new-password"
            enErreur={!!erreurs.confirmation}
            visible={voirMotDePasse}
            onBasculer={() => setVoirMotDePasse((v) => !v)}
          />
        </Champ>

        <div className="flex flex-col gap-1">
          <label className="flex items-start gap-3 text-sm">
            <input
              type="checkbox"
              checked={champs.consentement}
              onChange={(e) => modifier('consentement', e.target.checked)}
              className="mt-0.5 h-4 w-4 shrink-0 accent-[var(--color-vert)]"
            />
            <span>{t.consentement}</span>
          </label>
          {erreurs.consentement && (
            <p className="text-sm text-rouge-texte">{t.erreursChamps[erreurs.consentement]}</p>
          )}
        </div>

        {erreurServeur && (
          <p role="alert" className="rounded-lg bg-rouge-clair px-3 py-2 text-sm text-rouge-texte">
            {erreurServeur}
          </p>
        )}

        <button
          type="submit"
          disabled={envoi}
          className="rounded-xl bg-vert py-3 font-semibold text-white hover:bg-vert-fonce disabled:opacity-60"
        >
          {envoi ? t.envoiEnCours : t.creerCompte}
        </button>

        <p className="text-center text-sm text-texte-doux">
          {t.dejaCompte}{' '}
          <button type="button" onClick={onAllerConnexion} className="font-semibold text-vert hover:underline">
            {t.seConnecter}
          </button>
        </p>
      </form>
    </section>
  )
}

function Champ({ label, aide, erreur, children }: { label: string; aide?: string; erreur?: string; children: ReactNode }) {
  return (
    <label className="flex flex-col gap-1 text-sm">
      {label}
      {children}
      {erreur ? (
        <span className="text-rouge-texte">{erreur}</span>
      ) : (
        aide && <span className="text-xs text-texte-doux">{aide}</span>
      )}
    </label>
  )
}

function ChoixType(props: { actif: boolean; onChoisir: () => void; icone: ReactNode; titre: string; aide: string }) {
  return (
    <button
      type="button"
      onClick={props.onChoisir}
      aria-pressed={props.actif}
      className={`flex items-start gap-3 rounded-xl border p-4 text-left transition-colors ${
        props.actif ? 'border-vert bg-vert-clair ring-1 ring-vert' : 'border-bord bg-surface hover:border-vert/50'
      }`}
    >
      <span className="mt-0.5 text-vert">{props.icone}</span>
      <span>
        <span className="block font-semibold">{props.titre}</span>
        <span className="block text-xs text-texte-doux">{props.aide}</span>
      </span>
    </button>
  )
}
