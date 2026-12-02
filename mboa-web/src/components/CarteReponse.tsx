import { useRef, useState, type ReactNode } from 'react'
import type { OutilExecute } from '../api/client'
import type { Langue, Textes } from '../i18n'
import { construireDocument, imprimer, nomFichier } from '../utils/exportPdf'
import { premierOutilReussi } from '../utils/outils'
import { IconeCle, IconeCoche, IconePouceBas, IconePouceHaut, IconeTelecharger } from './Icones'
import TexteMarkdown from './TexteMarkdown'

interface Props {
  t: Textes
  langue: Langue
  /** Question de l'usager à laquelle répond cette carte (reprise dans le PDF). */
  question: string | null
  texte: string
  /** null pour une réponse relue depuis l'historique (outils non conservés). */
  outils: OutilExecute[] | null
  /** Montre, dans le panneau « Outils exécutés », les outils de cette réponse. */
  onVoirOutils: (outils: OutilExecute[]) => void
  /** Réponse enregistrée : null pour un visiteur, qui ne peut pas donner d'avis. */
  messageId: number | null
  avis: boolean | null
  /** Le clic sur 👍 (true) ou 👎 (false) ; le parent enregistre et met à jour l'avis. */
  onAvis: (utile: boolean) => Promise<void>
}

/** Réponse de l'assistant : texte, badge de vérification, outils utilisés, actions. */
export default function CarteReponse({
  t,
  langue,
  question,
  texte,
  outils,
  onVoirOutils,
  messageId,
  avis,
  onAvis,
}: Props) {
  const verifie = outils ? premierOutilReussi(outils) : null
  const zoneTexte = useRef<HTMLDivElement>(null)
  const [message, setMessage] = useState<string | null>(null)
  const peutDonnerAvis = messageId !== null

  async function cliquerAvis(utile: boolean) {
    setMessage(null)
    try {
      await onAvis(utile)
      setMessage(t.avisMerci)
    } catch {
      setMessage(t.avisErreur)
    }
  }

  /** Fonctionne aussi pour une réponse relue depuis l'historique : seuls les outils sont alors absents. */
  function exporter() {
    const date = new Date()
    const html = construireDocument(
      {
        question,
        reponseHtml: zoneTexte.current?.innerHTML ?? '',
        outils: outils ?? [],
        date,
        anglais: langue === 'EN',
      },
      { ...t.exportPdf, lignes: t.lignes },
    )
    imprimer(html, nomFichier(date))
  }

  return (
    <article className="max-w-3xl self-start rounded-2xl border border-bord bg-surface p-5 shadow-sm">
      <div ref={zoneTexte}>
        <TexteMarkdown texte={texte} />
      </div>

      {outils !== null && (
        <div className="mt-4 flex flex-wrap gap-2 text-sm">
          {verifie ? (
            <span className="inline-flex items-center gap-1.5 rounded-md bg-vert-clair px-2.5 py-1 font-medium text-vert">
              <IconeCoche /> {t.verifiePar(verifie)}
            </span>
          ) : (
            <span className="inline-flex items-center rounded-md bg-or-clair px-2.5 py-1 font-medium text-or-texte">
              {t.nonVerifie}
            </span>
          )}
        </div>
      )}

      {outils !== null && outils.length > 0 && (
        <button
          onClick={() => onVoirOutils(outils)}
          className="mt-3 inline-flex items-center gap-2 text-sm font-medium text-vert hover:underline"
        >
          <IconeCle /> {t.outilsUtilises(outils.length)}
        </button>
      )}

      <div className="mt-4 flex flex-wrap items-center justify-between gap-3 border-t border-bord pt-4">
        <button
          onClick={exporter}
          title={t.exportPdf.aide}
          className="inline-flex items-center gap-2 rounded-lg bg-vert px-4 py-2 text-sm font-semibold text-white hover:bg-vert-fonce"
        >
          <IconeTelecharger /> {t.exporterPdf}
        </button>
        <div className="flex flex-wrap items-center gap-2 text-sm text-texte-doux">
          {message ?? t.aide}
          <BoutonAvis
            actif={avis === true}
            libelle={peutDonnerAvis ? t.avisUtile : t.avisConnexion}
            desactive={!peutDonnerAvis}
            onClick={() => cliquerAvis(true)}
          >
            <IconePouceHaut />
          </BoutonAvis>
          <BoutonAvis
            actif={avis === false}
            libelle={peutDonnerAvis ? t.avisPasUtile : t.avisConnexion}
            desactive={!peutDonnerAvis}
            onClick={() => cliquerAvis(false)}
          >
            <IconePouceBas />
          </BoutonAvis>
        </div>
      </div>
    </article>
  )
}

function BoutonAvis({
  actif,
  libelle,
  desactive,
  onClick,
  children,
}: {
  actif: boolean
  libelle: string
  desactive: boolean
  onClick: () => void
  children: ReactNode
}) {
  return (
    <button
      onClick={onClick}
      disabled={desactive}
      aria-pressed={actif}
      aria-label={libelle}
      title={libelle}
      className={`rounded-lg border p-2 ${
        actif ? 'border-vert bg-vert text-white' : 'border-bord hover:border-vert hover:text-vert'
      } disabled:cursor-not-allowed disabled:opacity-50 disabled:hover:border-bord disabled:hover:text-texte-doux`}
    >
      {children}
    </button>
  )
}
