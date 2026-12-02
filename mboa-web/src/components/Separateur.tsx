/** Trait horizontal avec un mot au milieu (« ou »), entre le formulaire et le bouton Google. */
export default function Separateur({ texte }: { texte: string }) {
  return (
    <div className="flex items-center gap-3 text-xs uppercase text-texte-doux">
      <span className="h-px flex-1 bg-bord" />
      {texte}
      <span className="h-px flex-1 bg-bord" />
    </div>
  )
}
