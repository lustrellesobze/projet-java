import { describe, expect, it } from 'vitest'
import { construireDocument, echapper, nomFichier, type TextesExport } from './exportPdf'

const t: TextesExport = {
  titre: 'Exporter',
  question: 'Votre question',
  reponse: 'Réponse',
  outils: 'Outils utilisés',
  succes: 'Succès',
  echec: 'Échec',
  genereLe: (d) => `Généré le ${d}`,
  avertissement: 'Vérifiez auprès de l’administration.',
  lignes: (n) => `${n} lignes`,
}

describe('exportPdf', () => {
  it('échappe le texte de l’usager', () => {
    expect(echapper('<script>alert("x")</script>')).toBe('&lt;script&gt;alert(&quot;x&quot;)&lt;/script&gt;')
  })

  it('propose un nom de fichier daté', () => {
    expect(nomFichier(new Date(2026, 11, 2, 16, 36))).toBe('Mboa-Gouvia-reponse-2026-12-02-1636')
  })

  it('contient la question, la réponse, les outils et l’avertissement', () => {
    const html = construireDocument(
      {
        question: 'CNPS de <mes> employés',
        reponseHtml: '<table><tr><td>Employé 1</td></tr></table>',
        outils: [
          { nom: 'calculer_cotisations_cnps', parametres: '{"periode":"2026-12","salaires":[1,2]}', dureeMs: 117, succes: true },
        ],
        date: new Date(2026, 11, 2, 16, 36),
        anglais: false,
      },
      t,
    )
    expect(html).toContain('CNPS de &lt;mes&gt; employés')
    expect(html).toContain('<td>Employé 1</td>')
    expect(html).toContain('calculer_cotisations_cnps')
    expect(html).toContain('<dd>2 lignes</dd>')
    expect(html).toContain('Vérifiez auprès')
  })

  it('n’affiche pas de section outils quand il n’y en a pas', () => {
    const html = construireDocument(
      { question: null, reponseHtml: '<p>ok</p>', outils: [], date: new Date(), anglais: true },
      t,
    )
    expect(html).not.toContain('Outils utilisés')
    expect(html).not.toContain('Votre question')
  })
})
