import { describe, expect, it } from 'vitest'
import { lireApercuGoogle } from './jetonGoogle'

/** Fabrique un faux jeton (en-tête.contenu.signature) comme ceux de Google. */
function fauxJeton(contenu: object): string {
  const encoder = (objet: object) =>
    btoa(String.fromCharCode(...new TextEncoder().encode(JSON.stringify(objet))))
      .replace(/\+/g, '-')
      .replace(/\//g, '_')
      .replace(/=+$/, '')
  return `${encoder({ alg: 'RS256' })}.${encoder(contenu)}.signature`
}

describe('lireApercuGoogle', () => {
  it('lit le nom, l’e-mail et la photo, accents compris', () => {
    const jeton = fauxJeton({ email: 'awa@gmail.com', name: 'Awa Ngono Mballà', picture: 'https://photo/awa.jpg' })
    expect(lireApercuGoogle(jeton)).toEqual({
      email: 'awa@gmail.com',
      nom: 'Awa Ngono Mballà',
      photo: 'https://photo/awa.jpg',
    })
  })

  it('prend le début de l’e-mail quand le compte n’a pas de nom', () => {
    expect(lireApercuGoogle(fauxJeton({ email: 'awa@gmail.com' }))?.nom).toBe('awa')
  })

  it('renvoie null pour un jeton illisible', () => {
    expect(lireApercuGoogle('pas-un-jeton')).toBeNull()
    expect(lireApercuGoogle(fauxJeton({ name: 'sans e-mail' }))).toBeNull()
  })
})
