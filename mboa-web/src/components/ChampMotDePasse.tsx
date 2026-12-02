import { useState } from 'react'
import type { Textes } from '../i18n'
import { IconeOeil, IconeOeilBarre } from './Icones'

interface Props {
  t: Textes
  valeur: string
  onChange: (valeur: string) => void
  /** « current-password » pour la connexion, « new-password » pour l'inscription. */
  autoComplete: 'current-password' | 'new-password'
  enErreur?: boolean
  /** Imposé de l'extérieur pour afficher ou masquer deux champs en même temps (mot de passe et confirmation). */
  visible?: boolean
  onBasculer?: () => void
}

/** Champ de mot de passe avec l'icône d'œil pour afficher ou masquer ce qui est tapé. */
export default function ChampMotDePasse({ t, valeur, onChange, autoComplete, enErreur, visible, onBasculer }: Props) {
  const [visibleInterne, setVisibleInterne] = useState(false)
  const affiche = visible ?? visibleInterne
  const basculer = onBasculer ?? (() => setVisibleInterne((v) => !v))

  return (
    <div
      className={`flex items-center rounded-lg border bg-surface focus-within:border-vert ${
        enErreur ? 'border-rouge-texte' : 'border-bord'
      }`}
    >
      <input
        type={affiche ? 'text' : 'password'}
        autoComplete={autoComplete}
        value={valeur}
        onChange={(e) => onChange(e.target.value)}
        className="min-w-0 flex-1 rounded-lg bg-transparent px-3 py-2 outline-none"
      />
      <button
        type="button"
        onClick={basculer}
        aria-label={affiche ? t.masquer : t.afficher}
        title={affiche ? t.masquer : t.afficher}
        aria-pressed={affiche}
        className="flex h-10 w-10 shrink-0 items-center justify-center rounded-lg text-texte-doux hover:text-texte"
      >
        {affiche ? <IconeOeilBarre /> : <IconeOeil />}
      </button>
    </div>
  )
}
