import type { ReactNode } from 'react'
import type { TypeCompte } from '../api/client'
import type { Textes } from '../i18n'
import { IconeBatiment, IconeIdentite } from './Icones'

interface Props {
  t: Textes
  valeur: TypeCompte
  onChange: (type: TypeCompte) => void
}

/** Les deux cartes « Citoyen » et « Entreprise » du formulaire de création de compte. */
export default function ChoixTypeCompte({ t, valeur, onChange }: Props) {
  return (
    <fieldset className="flex flex-col gap-2">
      <legend className="mb-1 text-sm">{t.typeCompte}</legend>
      <div className="grid gap-3 sm:grid-cols-2">
        <Carte
          actif={valeur === 'CITOYEN'}
          onChoisir={() => onChange('CITOYEN')}
          icone={<IconeIdentite />}
          titre={t.typeCitoyen}
          aide={t.typeCitoyenAide}
        />
        <Carte
          actif={valeur === 'ENTREPRISE'}
          onChoisir={() => onChange('ENTREPRISE')}
          icone={<IconeBatiment />}
          titre={t.typeEntreprise}
          aide={t.typeEntrepriseAide}
        />
      </div>
    </fieldset>
  )
}

function Carte(props: { actif: boolean; onChoisir: () => void; icone: ReactNode; titre: string; aide: string }) {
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
