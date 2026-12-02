import { useState, type FormEvent } from 'react'
import { IconeCalculatrice, IconeCle, IconeEmployes, IconeIdentite } from '../components/Icones'
import type { Textes } from '../i18n'
import { formatFcfa } from '../utils/format'

interface Props {
  t: Textes
  /** Ouvre l'assistant et lui pose aussitôt la question. */
  onDemander: (question: string) => void
}

/**
 * Maquette 01 : page d'accueil des visiteurs. Un usager connecté arrive directement dans l'assistant.
 * L'exemple de réponse utilise un vrai calcul (taux de la DGI : 17,5 % + 10 % de centimes additionnels).
 */
const EXEMPLE = { chiffreAffairesHt: 1_000_000, tvaDeductible: 50_000 }
const TVA_COLLECTEE = Math.round(EXEMPLE.chiffreAffairesHt * 0.175) + Math.round(EXEMPLE.chiffreAffairesHt * 0.175 * 0.1)

export default function Accueil({ t, onDemander }: Props) {
  const [question, setQuestion] = useState('')

  function soumettre(e: FormEvent) {
    e.preventDefault()
    if (question.trim()) onDemander(question.trim())
  }

  return (
    <div className="flex-1 overflow-y-auto">
      {/* Bandeau principal */}
      <section className="mx-auto grid max-w-6xl items-center gap-10 px-4 py-12 md:px-8 lg:grid-cols-2 lg:py-20 [&>*]:min-w-0">
        <div className="flex flex-col gap-6">
          <span className="self-start rounded-full bg-vert-clair px-3 py-1 text-xs font-semibold text-vert">
            {t.landing.badge}
          </span>
          <h1 className="text-3xl font-bold leading-tight tracking-tight [overflow-wrap:anywhere] sm:text-4xl md:text-5xl">{t.landing.titre}</h1>
          <p className="text-lg text-texte-doux">{t.landing.sousTitre}</p>

          <form onSubmit={soumettre} className="flex flex-col gap-2">
            <label htmlFor="question-accueil" className="text-sm font-semibold">
              {t.landing.votreQuestion}
            </label>
            <div className="flex items-center gap-2 rounded-2xl border-2 border-vert bg-surface p-1.5">
              <input
                id="question-accueil"
                value={question}
                onChange={(e) => setQuestion(e.target.value)}
                placeholder={t.landing.exempleQuestion}
                className="min-w-0 flex-1 bg-transparent px-3 py-2 outline-none"
              />
              <button type="submit" className="rounded-xl bg-vert px-5 py-2.5 font-semibold text-white hover:bg-vert-fonce">
                {t.landing.demander}
              </button>
            </div>
          </form>

          <div className="flex flex-wrap gap-2">
            {t.landing.suggestions.map((s) => (
              <button
                key={s}
                onClick={() => onDemander(s)}
                className="rounded-full border border-vert/25 bg-vert-clair/60 px-3.5 py-1.5 text-sm text-vert hover:border-vert"
              >
                {s}
              </button>
            ))}
          </div>
        </div>

        {/* Exemple de réponse, avec un vrai calcul de TVA */}
        <figure className="rounded-3xl border border-bord bg-fond p-5" aria-label={t.landing.exemple}>
          <p className="mb-3 text-xs font-semibold uppercase tracking-wider text-texte-doux">{t.landing.exemple}</p>
          <p className="ml-auto w-fit max-w-[85%] rounded-2xl bg-vert px-4 py-2.5 text-white">{t.landing.exempleDemande}</p>
          <div className="mt-4 rounded-2xl border border-bord bg-surface p-4">
            <p className="text-[15px]">{t.landing.exempleReponse}</p>
            <dl className="mt-3 grid grid-cols-[1fr_auto] gap-y-2 text-sm">
              <dt className="text-texte-doux">{t.landing.tvaCollectee}</dt>
              <dd className="text-right font-semibold">{formatFcfa(TVA_COLLECTEE)}</dd>
              <dt className="text-texte-doux">{t.landing.tvaDeductible}</dt>
              <dd className="text-right font-semibold">{formatFcfa(EXEMPLE.tvaDeductible)}</dd>
              <dt className="border-t border-bord pt-2 font-semibold">{t.landing.tvaAPayer}</dt>
              <dd className="border-t border-bord pt-2 text-right font-bold">
                {formatFcfa(TVA_COLLECTEE - EXEMPLE.tvaDeductible)}
              </dd>
            </dl>
          </div>
          <div className="mt-3 flex flex-wrap gap-2 text-xs font-semibold">
            <span className="flex items-center gap-1.5 rounded-lg bg-vert-clair px-2.5 py-1.5 text-vert">
              <IconeCle /> {t.landing.outilExecute} : calculer_tva
            </span>
            <span className="rounded-lg bg-or/20 px-2.5 py-1.5">{t.landing.sourceExemple}</span>
          </div>
        </figure>
      </section>

      {/* Comment ça marche */}
      <section id="comment" className="border-y border-bord bg-fond py-16">
        <div className="mx-auto max-w-6xl px-4 md:px-8">
          <h2 className="text-3xl font-bold tracking-tight">{t.landing.principeTitre}</h2>
          <p className="mt-2 max-w-2xl text-texte-doux">{t.landing.principeTexte}</p>
          <ol className="mt-8 grid gap-5 md:grid-cols-3">
            {t.landing.etapes.map((etape, i) => (
              <li key={etape.titre} className="rounded-2xl border border-bord bg-surface p-6">
                <span className="grid h-9 w-9 place-items-center rounded-lg bg-vert font-bold text-white">{i + 1}</span>
                <h3 className="mt-4 text-lg font-semibold">{etape.titre}</h3>
                <p className="mt-2 text-sm text-texte-doux">{etape.texte}</p>
              </li>
            ))}
          </ol>
        </div>
      </section>

      {/* Domaines couverts */}
      <section className="py-16">
        <div className="mx-auto max-w-6xl px-4 md:px-8">
          <h2 className="text-3xl font-bold tracking-tight">{t.landing.domainesTitre}</h2>
          <ul className="mt-8 grid gap-5 md:grid-cols-3">
            {t.landing.domaines.map((domaine, i) => (
              <li key={domaine.titre} className="rounded-2xl border border-bord bg-surface p-6">
                <span className="text-vert">{[<IconeIdentite />, <IconeCalculatrice />, <IconeEmployes />][i]}</span>
                <h3 className="mt-4 text-lg font-semibold">{domaine.titre}</h3>
                <p className="mt-2 text-sm text-texte-doux">{domaine.texte}</p>
              </li>
            ))}
          </ul>
        </div>
      </section>

      <footer className="border-t border-bord bg-fond py-8">
        <p className="mx-auto max-w-6xl px-4 text-sm text-texte-doux md:px-8">{t.avertissement}</p>
      </footer>
    </div>
  )
}
