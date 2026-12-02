/** Erreur renvoyée par le serveur : on garde le code HTTP pour afficher un message traduit. */
export class ErreurApi extends Error {
  readonly statut: number

  constructor(statut: number, message: string) {
    super(message)
    this.name = 'ErreurApi'
    this.statut = statut
  }
}
