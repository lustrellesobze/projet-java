// Export d'une réponse de l'assistant en PDF.
// On prépare une page imprimable propre (en-tête, question, réponse, outils, avertissement) dans un
// cadre invisible, puis on ouvre la fenêtre d'impression du navigateur : l'usager choisit
// « Enregistrer au format PDF ». Le texte du PDF reste sélectionnable et les tableaux restent nets.

import type { OutilExecute } from '../api/client'
import { parametresLisibles } from './outils'

export interface TextesExport {
  titre: string
  question: string
  reponse: string
  outils: string
  succes: string
  echec: string
  genereLe: (date: string) => string
  avertissement: string
  lignes: (n: number) => string
}

export interface ContenuExport {
  question: string | null
  /** HTML de la réponse, déjà affiché à l'écran (produit par TexteMarkdown, donc sans HTML de l'IA). */
  reponseHtml: string
  outils: OutilExecute[]
  date: Date
  anglais: boolean
}

/** Échappe le texte saisi par l'usager avant de l'insérer dans la page. */
export function echapper(texte: string): string {
  return texte
    .replaceAll('&', '&amp;')
    .replaceAll('<', '&lt;')
    .replaceAll('>', '&gt;')
    .replaceAll('"', '&quot;')
    .replaceAll("'", '&#39;')
}

/** Nom proposé pour le fichier : « Mboa-Gouvia-reponse-2026-12-02-1636 ». */
export function nomFichier(date: Date): string {
  const deux = (n: number) => String(n).padStart(2, '0')
  return `Mboa-Gouvia-reponse-${date.getFullYear()}-${deux(date.getMonth() + 1)}-${deux(date.getDate())}-${deux(
    date.getHours(),
  )}${deux(date.getMinutes())}`
}

const STYLE = `
  @page { size: A4; margin: 18mm 16mm; }
  * { box-sizing: border-box; }
  body { font-family: Inter, "Segoe UI", Arial, sans-serif; color: #1c2321; font-size: 11pt; line-height: 1.5; margin: 0; }
  header { display: flex; justify-content: space-between; align-items: baseline; border-bottom: 2px solid #1f7a4d; padding-bottom: 8px; margin-bottom: 16px; }
  header h1 { font-size: 16pt; color: #1f7a4d; margin: 0; }
  header p { margin: 0; color: #5b6661; font-size: 9pt; }
  h2 { font-size: 10pt; text-transform: uppercase; letter-spacing: .05em; color: #5b6661; margin: 18px 0 6px; }
  .question { background: #e6f2ec; border-radius: 8px; padding: 10px 14px; margin: 0; white-space: pre-wrap; }
  .reponse p { margin: 6px 0; }
  .reponse table { border-collapse: collapse; width: 100%; margin: 8px 0; font-size: 10pt; }
  .reponse th, .reponse td { border: 1px solid #d5dcd8; padding: 5px 8px; text-align: left; }
  .reponse th { background: #f2f4f3; }
  .reponse a { color: #1f7a4d; }
  .reponse ul, .reponse ol { padding-left: 22px; }
  .outil { border: 1px solid #d5dcd8; border-radius: 8px; padding: 8px 12px; margin: 6px 0; break-inside: avoid; }
  .outil strong { font-family: Consolas, monospace; }
  .outil span { float: right; font-size: 9pt; }
  .outil dl { display: grid; grid-template-columns: auto 1fr; gap: 0 12px; margin: 4px 0 0; font-size: 9.5pt; }
  .outil dt { color: #5b6661; }
  .outil dd { margin: 0; }
  footer { margin-top: 22px; border-top: 1px solid #d5dcd8; padding-top: 8px; color: #5b6661; font-size: 9pt; }
`

/** Construit la page complète à imprimer. */
export function construireDocument(c: ContenuExport, t: TextesExport): string {
  const date = c.date.toLocaleString(c.anglais ? 'en-GB' : 'fr-FR', { dateStyle: 'long', timeStyle: 'short' })
  const outils = c.outils
    .map((o) => {
      const parametres = parametresLisibles(o.parametres, t.lignes)
        .map(([cle, valeur]) => `<dt>${echapper(cle)}</dt><dd>${echapper(valeur)}</dd>`)
        .join('')
      return `<div class="outil"><strong>${echapper(o.nom)}</strong><span>${o.succes ? t.succes : t.echec}</span>${
        parametres ? `<dl>${parametres}</dl>` : ''
      }</div>`
    })
    .join('')

  return `<!doctype html>
<html lang="${c.anglais ? 'en' : 'fr'}">
<head><meta charset="utf-8"><title>${nomFichier(c.date)}</title><style>${STYLE}</style></head>
<body>
  <header><h1>Mboa Gouvia</h1><p>${echapper(t.genereLe(date))}</p></header>
  ${c.question ? `<h2>${t.question}</h2><p class="question">${echapper(c.question)}</p>` : ''}
  <h2>${t.reponse}</h2>
  <div class="reponse">${c.reponseHtml}</div>
  ${outils ? `<h2>${t.outils}</h2>${outils}` : ''}
  <footer>${echapper(t.avertissement)}</footer>
</body>
</html>`
}

/** Ouvre la fenêtre d'impression du navigateur sur la page préparée, sans quitter l'application. */
export function imprimer(html: string, titre: string): void {
  const cadre = document.createElement('iframe')
  cadre.setAttribute('aria-hidden', 'true')
  cadre.style.cssText = 'position:fixed;right:0;bottom:0;width:0;height:0;border:0;'
  document.body.appendChild(cadre)
  const fenetre = cadre.contentWindow
  if (!fenetre) {
    cadre.remove()
    return
  }
  fenetre.document.open()
  fenetre.document.write(html)
  fenetre.document.close()
  // Le nom proposé pour le fichier PDF vient du titre de la page principale.
  const titreAvant = document.title
  document.title = titre
  const nettoyer = () => {
    document.title = titreAvant
    setTimeout(() => cadre.remove(), 1000)
  }
  fenetre.addEventListener('afterprint', nettoyer, { once: true })
  setTimeout(() => {
    fenetre.focus()
    fenetre.print()
    // Certains navigateurs n'envoient pas « afterprint » : on nettoie de toute façon.
    setTimeout(nettoyer, 60_000)
  }, 250)
}
