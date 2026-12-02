import { useEffect, useState } from 'react'
import { lireEcheances, type EcheanceAVenir, type PublicEcheance } from '../api/client'
import { IconeCalendrier } from '../components/Icones'
import type { Langue, Textes } from '../i18n'
import { dateLisible, libelleJours, urgence } from '../utils/echeances'
import { messageErreurServeur } from '../utils/formulaires'

interface Props {
  t: Textes
  langue: Langue
  onRetour: () => void
}

const FILTRES: PublicEcheance[] = ['TOUS', 'ENTREPRISE', 'PARTICULIER']

const COULEURS = {
  urgent: 'bg-rouge-clair text-rouge-texte',
  proche: 'bg-or/20 text-texte',
  lointaine: 'bg-vert-clair text-vert',
}

/** CU-09 : écran Échéancier, les prochaines dates limites fiscales et sociales. */
export default function Echeancier({ t, langue, onRetour }: Props) {
  const [pour, setPour] = useState<PublicEcheance>('TOUS')
  const [echeances, setEcheances] = useState<EcheanceAVenir[] | null>(null)
  const [erreur, setErreur] = useState<string | null>(null)

  useEffect(() => {
    let annule = false
    setEcheances(null)
    setErreur(null)
    lireEcheances(pour, langue)
      .then((liste) => !annule && setEcheances(liste))
      .catch((err) => !annule && setErreur(messageErreurServeur(err, t)))
    return () => {
      annule = true
    }
  }, [pour, langue, t])

  return (
    <section className="flex-1 overflow-y-auto px-4 py-8">
      <div className="mx-auto flex max-w-3xl flex-col gap-6">
        <button onClick={onRetour} className="self-start text-sm font-semibold text-vert hover:underline">
          ← {t.assistant}
        </button>

        <div>
          <h1 className="text-2xl font-semibold">{t.echeancier}</h1>
          <p className="mt-1 text-texte-doux">{t.echeancierSousTitre}</p>
        </div>

        <div className="flex flex-wrap gap-2" role="group" aria-label={t.echeancierFiltre}>
          {FILTRES.map((f) => (
            <button
              key={f}
              onClick={() => setPour(f)}
              aria-pressed={pour === f}
              className={`rounded-full border px-4 py-1.5 text-sm font-medium ${
                pour === f ? 'border-vert bg-vert text-white' : 'border-bord bg-surface hover:border-vert/50'
              }`}
            >
              {t.publics[f]}
            </button>
          ))}
        </div>

        {erreur && (
          <p role="alert" className="rounded-lg bg-rouge-clair px-3 py-2 text-sm text-rouge-texte">
            {erreur}
          </p>
        )}
        {!erreur && echeances === null && <p className="text-texte-doux">{t.chargement}</p>}
        {echeances?.length === 0 && <p className="text-texte-doux">{t.aucuneEcheance}</p>}

        <ul className="flex flex-col gap-3">
          {echeances?.map((e) => (
            <li
              key={`${e.libelle}-${e.date}`}
              className="flex items-start gap-4 rounded-2xl border border-bord bg-surface p-4 shadow-sm"
            >
              <span className="mt-0.5 grid h-10 w-10 shrink-0 place-items-center rounded-xl bg-vert-clair text-vert">
                <IconeCalendrier />
              </span>
              <div className="min-w-0 flex-1">
                <div className="flex flex-wrap items-center gap-2">
                  <p className="font-semibold">{dateLisible(e.date, langue === 'EN')}</p>
                  <span className={`rounded-full px-2.5 py-0.5 text-xs font-semibold ${COULEURS[urgence(e.joursRestants)]}`}>
                    {libelleJours(e.joursRestants, t)}
                  </span>
                </div>
                <p className="mt-1">{e.libelle}</p>
                <p className="mt-2 text-xs text-texte-doux">
                  {t.periodicites[e.periodicite]} · {t.publics[e.concerne]} ·{' '}
                  {e.urlSource ? (
                    <a href={e.urlSource} target="_blank" rel="noopener noreferrer" className="underline">
                      {e.source}
                    </a>
                  ) : (
                    e.source
                  )}
                </p>
              </div>
            </li>
          ))}
        </ul>

        <p className="text-xs text-texte-doux">{t.echeancierAvertissement}</p>
      </div>
    </section>
  )
}
