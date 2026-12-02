import { useState, type FormEvent } from 'react'
import { connecter, type Role } from '../api/client'
import ChampMotDePasse from '../components/ChampMotDePasse'
import type { Textes } from '../i18n'
import { messageErreurServeur } from '../utils/formulaires'

interface Props {
  t: Textes
  onConnecte: (role: Role) => void
  onAllerInscription: () => void
}

export default function Connexion({ t, onConnecte, onAllerInscription }: Props) {
  const [email, setEmail] = useState('')
  const [motDePasse, setMotDePasse] = useState('')
  const [erreur, setErreur] = useState<string | null>(null)
  const [envoi, setEnvoi] = useState(false)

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

  return (
    <section className="flex flex-1 items-start justify-center overflow-y-auto px-4 py-12">
      <form
        onSubmit={soumettre}
        className="flex w-full max-w-md flex-col gap-4 rounded-2xl border border-bord bg-surface p-6 shadow-sm"
      >
        <h1 className="text-xl font-semibold">{t.connexion}</h1>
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
    </section>
  )
}
