import { describe, expect, it } from 'vitest'
import { tailleSuivante, tailleValide } from './taille'

describe('tailleSuivante', () => {
  it('fait le tour des tailles proposées', () => {
    expect(tailleSuivante(100)).toBe(112)
    expect(tailleSuivante(112)).toBe(125)
    expect(tailleSuivante(125)).toBe(100)
  })

  it('repart de la plus petite pour une valeur inconnue', () => {
    expect(tailleSuivante(140)).toBe(100)
  })
})

describe('tailleValide', () => {
  it('garde une taille proposée et remplace le reste par 100', () => {
    expect(tailleValide('112')).toBe(112)
    expect(tailleValide(null)).toBe(100)
    expect(tailleValide('abc')).toBe(100)
  })
})
