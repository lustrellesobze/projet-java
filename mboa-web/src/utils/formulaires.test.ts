import { describe, expect, it } from 'vitest'
import { ErreurApi } from '../api/erreurs'
import { textesPour } from '../i18n'
import { messageErreurServeur, verifierInscription } from './formulaires'

const correct = {
  nom: 'Awa Ngono',
  email: 'awa@exemple.cm',
  motDePasse: 'MotDePasse2026',
  confirmation: 'MotDePasse2026',
  consentement: true,
}

describe('verifierInscription', () => {
  it('accepte un formulaire correct', () => {
    expect(verifierInscription(correct)).toEqual({})
  })

  it('signale chaque champ incorrect', () => {
    expect(
      verifierInscription({ nom: '  ', email: 'awa@', motDePasse: 'court', confirmation: 'autre', consentement: false }),
    ).toEqual({
      nom: 'nomVide',
      email: 'emailInvalide',
      motDePasse: 'motDePasseCourt',
      confirmation: 'confirmationDifferente',
      consentement: 'consentementManquant',
    })
  })

  it('exige au moins 8 caractères, comme le serveur', () => {
    expect(verifierInscription({ ...correct, motDePasse: '1234567', confirmation: '1234567' }).motDePasse).toBe(
      'motDePasseCourt',
    )
    expect(verifierInscription({ ...correct, motDePasse: '12345678', confirmation: '12345678' })).toEqual({})
  })
})

describe('messageErreurServeur', () => {
  const fr = textesPour('FR')
  const en = textesPour('EN')

  it('traduit les codes connus', () => {
    expect(messageErreurServeur(new ErreurApi(409, 'Un compte existe déjà'), en)).toBe(en.erreurs.emailDejaUtilise)
    expect(messageErreurServeur(new ErreurApi(401, 'x'), fr)).toBe(fr.erreurs.identifiantsInvalides)
    expect(messageErreurServeur(new ErreurApi(423, 'x'), fr)).toBe(fr.erreurs.compteVerrouille)
    expect(messageErreurServeur(new ErreurApi(503, 'x'), fr)).toBe(fr.erreurs.serveurIndisponible)
  })

  it('garde le message du serveur pour les autres codes', () => {
    expect(messageErreurServeur(new ErreurApi(400, '8 caractères minimum'), fr)).toBe('8 caractères minimum')
  })

  it('signale un serveur injoignable', () => {
    expect(messageErreurServeur(new TypeError('Failed to fetch'), fr)).toBe(fr.erreurs.serveurIndisponible)
  })
})
