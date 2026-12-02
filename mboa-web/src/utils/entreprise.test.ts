import { describe, expect, it } from 'vitest'
import { lireSalaire, masseSalariale, niuValide, normaliserNiu } from './entreprise'

describe('niuValide', () => {
  it('accepte une lettre, 12 chiffres, une lettre', () => {
    expect(niuValide('M012345678901A')).toBe(true)
    expect(niuValide(' m012345678901a ')).toBe(true)
    expect(normaliserNiu(' m012345678901a ')).toBe('M012345678901A')
  })

  it('refuse les autres formats', () => {
    expect(niuValide('M01234567890A')).toBe(false)
    expect(niuValide('012345678901AB')).toBe(false)
    expect(niuValide('')).toBe(false)
  })
})

describe('lireSalaire', () => {
  it('lit les montants avec espaces', () => {
    expect(lireSalaire('180 000')).toBe(180000)
    expect(lireSalaire('180000,50')).toBe(180000.5)
  })

  it('refuse le vide, le texte et le zéro', () => {
    expect(lireSalaire('')).toBeNull()
    expect(lireSalaire('abc')).toBeNull()
    expect(lireSalaire('0')).toBeNull()
  })
})

describe('masseSalariale', () => {
  it('ne compte que les employés actifs', () => {
    expect(
      masseSalariale([
        { id: 1, nom: 'A', salaireBrutMensuel: 150000, dateEmbauche: null, actif: true },
        { id: 2, nom: 'B', salaireBrutMensuel: 250000, dateEmbauche: null, actif: true },
        { id: 3, nom: 'C', salaireBrutMensuel: 900000, dateEmbauche: null, actif: false },
      ]),
    ).toBe(400000)
  })
})
