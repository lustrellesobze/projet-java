import { describe, expect, it } from 'vitest'
import { textesPour } from '../i18n'
import { dateLisible, libelleJours, urgence } from './echeances'

describe('urgence', () => {
  it('classe selon le nombre de jours restants', () => {
    expect(urgence(0)).toBe('urgent')
    expect(urgence(7)).toBe('urgent')
    expect(urgence(8)).toBe('proche')
    expect(urgence(30)).toBe('proche')
    expect(urgence(31)).toBe('lointaine')
  })
})

describe('libelleJours', () => {
  it('écrit le délai dans la langue de l’interface', () => {
    const fr = textesPour('FR')
    const en = textesPour('EN')
    expect(libelleJours(0, fr)).toBe(fr.aujourdhui)
    expect(libelleJours(1, en)).toBe(en.demain)
    expect(libelleJours(13, fr)).toBe('Dans 13 jours')
    expect(libelleJours(13, en)).toBe('In 13 days')
  })
})

describe('dateLisible', () => {
  it('garde le bon jour, sans décalage de fuseau horaire', () => {
    expect(dateLisible('2026-12-15', false)).toContain('15')
    expect(dateLisible('2026-12-15', false)).toContain('2026')
  })
})
