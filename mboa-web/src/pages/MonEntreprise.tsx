import { useEffect, useState, type ChangeEvent, type FormEvent, type ReactNode } from 'react'
import {
  ajouterEmploye,
  enregistrerEntreprise,
  ErreurApi,
  importerEmployes,
  lireEntreprise,
  listerEmployes,
  modifierEmploye,
  supprimerEmploye,
  type Employe,
  type InfosEntreprise,
  type RegimeFiscal,
  type ResultatImport,
  type Role,
} from '../api/client'
import type { Langue, Textes } from '../i18n'
import { dateLisible } from '../utils/echeances'
import { lireSalaire, masseSalariale, niuValide, normaliserNiu } from '../utils/entreprise'
import { formatFcfa } from '../utils/format'
import { messageErreurServeur } from '../utils/formulaires'

interface Props {
  t: Textes
  langue: Langue
  role: Role | null
  onRetour: () => void
  onConnexion: () => void
  /** Envoie une question à l'assistant (bouton « Calculer les cotisations CNPS de mes employés »). */
  onDemander: (question: string) => void
}

const REGIMES: RegimeFiscal[] = ['REEL', 'SIMPLIFIE', 'LIBERATOIRE']
const STYLE_CHAMP = 'rounded-lg border border-bord bg-surface px-3 py-2 outline-none focus:border-vert'
const STYLE_CARTE = 'flex flex-col gap-4 rounded-2xl border border-bord bg-surface p-5 shadow-sm'

/** Maquette 06 : l'entreprise du représentant et ses employés (CU-18, CU-19). */
export default function MonEntreprise({ t, langue, role, onRetour, onConnexion, onDemander }: Props) {
  const te = t.entreprise

  if (role !== 'REPRESENTANT') {
    return (
      <Cadre t={t} onRetour={onRetour}>
        <div className={STYLE_CARTE}>
          <p>{role === null ? te.connexionRequise : te.reserve}</p>
          {role === null && (
            <button
              onClick={onConnexion}
              className="self-start rounded-xl bg-vert px-5 py-2.5 font-semibold text-white hover:bg-vert-fonce"
            >
              {t.seConnecter}
            </button>
          )}
        </div>
      </Cadre>
    )
  }
  return <EspaceEntreprise t={t} langue={langue} onRetour={onRetour} onDemander={onDemander} />
}

function EspaceEntreprise({ t, langue, onRetour, onDemander }: Omit<Props, 'role' | 'onConnexion'>) {
  // undefined : chargement ; null : pas encore renseignée.
  const [entreprise, setEntreprise] = useState<InfosEntreprise | null | undefined>(undefined)
  const [employes, setEmployes] = useState<Employe[]>([])
  const [erreur, setErreur] = useState<string | null>(null)

  useEffect(() => {
    let annule = false
    lireEntreprise()
      .then(async (e) => {
        if (annule) return
        setEntreprise(e)
        if (e) {
          const liste = await listerEmployes()
          if (!annule) setEmployes(liste)
        }
      })
      .catch((err) => !annule && setErreur(messageErreurServeur(err, t)))
    return () => {
      annule = true
    }
  }, [t])

  return (
    <Cadre t={t} onRetour={onRetour}>
      {erreur && <Alerte>{erreur}</Alerte>}
      {entreprise === undefined && !erreur && <p className="text-texte-doux">{t.chargement}</p>}
      {entreprise !== undefined && (
        <FicheEntreprise t={t} entreprise={entreprise} onEnregistree={setEntreprise} />
      )}
      {entreprise && (
        <ListeEmployes t={t} langue={langue} employes={employes} onChange={setEmployes} onDemander={onDemander} />
      )}
    </Cadre>
  )
}

function Cadre({ t, onRetour, children }: { t: Textes; onRetour: () => void; children: ReactNode }) {
  return (
    <section className="flex-1 overflow-y-auto px-4 py-8">
      <div className="mx-auto flex max-w-3xl flex-col gap-6 [&>*]:min-w-0">
        <button onClick={onRetour} className="self-start text-sm font-semibold text-vert hover:underline">
          ← {t.assistant}
        </button>
        <div>
          <h1 className="text-2xl font-semibold">{t.monEntreprise}</h1>
          <p className="mt-1 text-texte-doux">{t.entreprise.sousTitre}</p>
        </div>
        {children}
      </div>
    </section>
  )
}

function Alerte({ children, succes = false }: { children: ReactNode; succes?: boolean }) {
  return (
    <p
      role={succes ? 'status' : 'alert'}
      className={`rounded-lg px-3 py-2 text-sm ${succes ? 'bg-vert-clair text-vert' : 'bg-rouge-clair text-rouge-texte'}`}
    >
      {children}
    </p>
  )
}

function Champ({ label, aide, children }: { label: string; aide?: string; children: ReactNode }) {
  return (
    <label className="flex min-w-0 flex-col gap-1 text-sm">
      {label}
      {children}
      {aide && <span className="text-xs text-texte-doux">{aide}</span>}
    </label>
  )
}

// ---------- Informations de l'entreprise ----------

function FicheEntreprise({
  t,
  entreprise,
  onEnregistree,
}: {
  t: Textes
  entreprise: InfosEntreprise | null
  onEnregistree: (e: InfosEntreprise) => void
}) {
  const te = t.entreprise
  const [edition, setEdition] = useState(entreprise === null)
  const [champs, setChamps] = useState({
    raisonSociale: entreprise?.raisonSociale ?? '',
    niu: entreprise?.niu ?? '',
    regimeFiscal: entreprise?.regimeFiscal ?? ('REEL' as RegimeFiscal),
    ville: entreprise?.ville ?? '',
  })
  const [erreur, setErreur] = useState<string | null>(null)
  const [message, setMessage] = useState<string | null>(null)
  const [envoi, setEnvoi] = useState(false)

  async function enregistrer(e: FormEvent) {
    e.preventDefault()
    setMessage(null)
    if (champs.raisonSociale.trim() === '') return setErreur(te.erreurs.raisonSociale)
    if (!niuValide(champs.niu)) return setErreur(te.erreurs.niu)
    setErreur(null)
    setEnvoi(true)
    try {
      const resultat = await enregistrerEntreprise({ ...champs, niu: normaliserNiu(champs.niu) })
      onEnregistree(resultat)
      setEdition(false)
      setMessage(te.enregistre)
    } catch (err) {
      setErreur(err instanceof ErreurApi && err.statut === 409 ? te.erreurs.niuPris : messageErreurServeur(err, t))
    } finally {
      setEnvoi(false)
    }
  }

  if (!edition && entreprise) {
    return (
      <div className={STYLE_CARTE}>
        <div className="flex flex-wrap items-start justify-between gap-3">
          <div className="min-w-0">
            <h2 className="text-lg font-semibold [overflow-wrap:anywhere]">{entreprise.raisonSociale}</h2>
            <p className="mt-1 text-sm text-texte-doux">
              {te.regimes[entreprise.regimeFiscal]}
              {entreprise.ville && ` · ${entreprise.ville}`}
            </p>
            <p className="mt-1 font-mono text-sm">NIU {entreprise.niu}</p>
          </div>
          <button
            onClick={() => {
              setMessage(null)
              setEdition(true)
            }}
            className="rounded-lg border border-bord px-3 py-1.5 text-sm font-medium hover:border-vert"
          >
            {te.modifier}
          </button>
        </div>
        {message && <Alerte succes>{message}</Alerte>}
      </div>
    )
  }

  return (
    <form onSubmit={enregistrer} noValidate className={STYLE_CARTE}>
      <h2 className="text-lg font-semibold">{te.infos}</h2>
      {entreprise === null && <p className="text-sm text-texte-doux">{te.aRenseigner}</p>}
      <div className="grid gap-4 sm:grid-cols-2">
        <Champ label={te.raisonSociale}>
          <input
            value={champs.raisonSociale}
            maxLength={200}
            onChange={(e) => setChamps({ ...champs, raisonSociale: e.target.value })}
            className={STYLE_CHAMP}
          />
        </Champ>
        <Champ label={te.niu} aide={te.aideNiu}>
          <input
            value={champs.niu}
            maxLength={14}
            onChange={(e) => setChamps({ ...champs, niu: e.target.value.toUpperCase() })}
            className={`${STYLE_CHAMP} font-mono`}
          />
        </Champ>
        <Champ label={te.regime}>
          <select
            value={champs.regimeFiscal}
            onChange={(e) => setChamps({ ...champs, regimeFiscal: e.target.value as RegimeFiscal })}
            className={STYLE_CHAMP}
          >
            {REGIMES.map((r) => (
              <option key={r} value={r}>
                {te.regimes[r]}
              </option>
            ))}
          </select>
        </Champ>
        <Champ label={te.ville}>
          <input
            value={champs.ville}
            maxLength={100}
            onChange={(e) => setChamps({ ...champs, ville: e.target.value })}
            className={STYLE_CHAMP}
          />
        </Champ>
      </div>
      {erreur && <Alerte>{erreur}</Alerte>}
      <div className="flex gap-2">
        <button
          type="submit"
          disabled={envoi}
          className="rounded-xl bg-vert px-5 py-2.5 font-semibold text-white hover:bg-vert-fonce disabled:opacity-60"
        >
          {envoi ? t.envoiEnCours : te.enregistrer}
        </button>
        {entreprise && (
          <button type="button" onClick={() => setEdition(false)} className="rounded-xl px-4 py-2.5 hover:bg-fond">
            {te.annuler}
          </button>
        )}
      </div>
    </form>
  )
}

// ---------- Employés ----------

interface Saisie {
  nom: string
  salaire: string
  dateEmbauche: string
}
const SAISIE_VIDE: Saisie = { nom: '', salaire: '', dateEmbauche: '' }

function ListeEmployes({
  t,
  langue,
  employes,
  onChange,
  onDemander,
}: {
  t: Textes
  langue: Langue
  employes: Employe[]
  onChange: (liste: Employe[]) => void
  onDemander: (question: string) => void
}) {
  const te = t.entreprise
  const [saisie, setSaisie] = useState<Saisie>(SAISIE_VIDE)
  // Employé en cours de modification ; null : le formulaire ajoute un nouvel employé.
  const [enEdition, setEnEdition] = useState<Employe | null>(null)
  const [erreur, setErreur] = useState<string | null>(null)
  const [rapport, setRapport] = useState<ResultatImport | null>(null)
  const [envoi, setEnvoi] = useState(false)
  const actifs = employes.filter((e) => e.actif).length

  const trier = (liste: Employe[]) => [...liste].sort((a, b) => a.nom.localeCompare(b.nom, 'fr'))

  async function valider(e: FormEvent) {
    e.preventDefault()
    setRapport(null)
    const salaire = lireSalaire(saisie.salaire)
    if (saisie.nom.trim() === '') return setErreur(te.erreurs.nom)
    if (salaire === null) return setErreur(te.erreurs.salaire)
    setErreur(null)
    setEnvoi(true)
    const demande = { nom: saisie.nom.trim(), salaireBrutMensuel: salaire, dateEmbauche: saisie.dateEmbauche || null }
    try {
      if (enEdition) {
        const modifie = await modifierEmploye(enEdition.id, { ...demande, actif: enEdition.actif })
        onChange(trier(employes.map((x) => (x.id === modifie.id ? modifie : x))))
      } else {
        onChange(trier([...employes, await ajouterEmploye(demande)]))
      }
      setSaisie(SAISIE_VIDE)
      setEnEdition(null)
    } catch (err) {
      setErreur(messageErreurServeur(err, t))
    } finally {
      setEnvoi(false)
    }
  }

  function editer(employe: Employe) {
    setErreur(null)
    setEnEdition(employe)
    setSaisie({
      nom: employe.nom,
      salaire: String(employe.salaireBrutMensuel),
      dateEmbauche: employe.dateEmbauche ?? '',
    })
  }

  async function basculerActif(employe: Employe) {
    try {
      const modifie = await modifierEmploye(employe.id, {
        nom: employe.nom,
        salaireBrutMensuel: employe.salaireBrutMensuel,
        dateEmbauche: employe.dateEmbauche,
        actif: !employe.actif,
      })
      onChange(employes.map((x) => (x.id === modifie.id ? modifie : x)))
    } catch (err) {
      setErreur(messageErreurServeur(err, t))
    }
  }

  async function supprimer(employe: Employe) {
    if (!window.confirm(te.confirmerSuppression(employe.nom))) return
    try {
      await supprimerEmploye(employe.id)
      onChange(employes.filter((x) => x.id !== employe.id))
      if (enEdition?.id === employe.id) {
        setEnEdition(null)
        setSaisie(SAISIE_VIDE)
      }
    } catch (err) {
      setErreur(messageErreurServeur(err, t))
    }
  }

  async function importer(e: ChangeEvent<HTMLInputElement>) {
    const fichier = e.target.files?.[0]
    e.target.value = ''
    if (!fichier) return
    setErreur(null)
    setRapport(null)
    try {
      const resultat = await importerEmployes(await fichier.text())
      setRapport(resultat)
      onChange(await listerEmployes())
    } catch (err) {
      setErreur(messageErreurServeur(err, t))
    }
  }

  return (
    <div className={STYLE_CARTE}>
      <div className="flex flex-wrap items-center justify-between gap-3">
        <h2 className="text-lg font-semibold">
          {te.employes} <span className="text-texte-doux">({employes.length})</span>
        </h2>
        <label className="cursor-pointer rounded-lg border border-bord px-3 py-1.5 text-sm font-medium hover:border-vert">
          {te.importer}
          <input type="file" accept=".csv,text/csv,text/plain" onChange={importer} className="sr-only" />
        </label>
      </div>
      <p className="-mt-2 text-xs text-texte-doux">{te.aideImport}</p>

      {rapport && (
        <div className="flex flex-col gap-1">
          <Alerte succes>{te.resultatImport(rapport.importes)}</Alerte>
          {rapport.rejetees.map((r) => (
            <p key={r.numero} className="text-sm text-rouge-texte">
              {te.ligneRejetee(r.numero, r.raison)}
            </p>
          ))}
        </div>
      )}

      <form onSubmit={valider} noValidate className="grid gap-3 rounded-xl bg-fond p-3 sm:grid-cols-[2fr_1.3fr_1.2fr_auto] sm:items-end">
        <Champ label={te.nom}>
          <input
            value={saisie.nom}
            maxLength={150}
            onChange={(e) => setSaisie({ ...saisie, nom: e.target.value })}
            className={STYLE_CHAMP}
          />
        </Champ>
        <Champ label={te.salaire}>
          <input
            value={saisie.salaire}
            inputMode="decimal"
            onChange={(e) => setSaisie({ ...saisie, salaire: e.target.value })}
            className={STYLE_CHAMP}
          />
        </Champ>
        <Champ label={te.dateEmbauche}>
          <input
            type="date"
            value={saisie.dateEmbauche}
            onChange={(e) => setSaisie({ ...saisie, dateEmbauche: e.target.value })}
            className={STYLE_CHAMP}
          />
        </Champ>
        <div className="flex gap-2">
          <button
            type="submit"
            disabled={envoi}
            className="flex-1 rounded-lg bg-vert px-4 py-2 font-semibold text-white hover:bg-vert-fonce disabled:opacity-60"
          >
            {enEdition ? te.enregistrer : te.ajouter}
          </button>
          {enEdition && (
            <button
              type="button"
              onClick={() => {
                setEnEdition(null)
                setSaisie(SAISIE_VIDE)
                setErreur(null)
              }}
              className="rounded-lg px-3 py-2 hover:bg-surface"
            >
              {te.annuler}
            </button>
          )}
        </div>
      </form>
      {erreur && <Alerte>{erreur}</Alerte>}

      {employes.length === 0 ? (
        <p className="text-sm text-texte-doux">{te.aucunEmploye}</p>
      ) : (
        <ul className="flex flex-col divide-y divide-bord">
          {employes.map((e) => (
            <li key={e.id} className="flex flex-wrap items-center gap-x-4 gap-y-2 py-3">
              <div className="min-w-[12rem] flex-1">
                <p className={`font-medium [overflow-wrap:anywhere] ${e.actif ? '' : 'text-texte-doux line-through'}`}>
                  {e.nom}
                </p>
                <p className="text-sm text-texte-doux">
                  {formatFcfa(e.salaireBrutMensuel)}
                  {e.dateEmbauche && ` · ${dateLisible(e.dateEmbauche, langue === 'EN')}`}
                  {!e.actif && ` · ${te.inactif}`}
                </p>
              </div>
              <div className="flex flex-wrap gap-1 text-sm">
                <button onClick={() => editer(e)} className="rounded-lg px-2.5 py-1 hover:bg-fond">
                  {te.modifier}
                </button>
                <button onClick={() => basculerActif(e)} className="rounded-lg px-2.5 py-1 hover:bg-fond">
                  {e.actif ? te.desactiver : te.reactiver}
                </button>
                <button onClick={() => supprimer(e)} className="rounded-lg px-2.5 py-1 text-rouge-texte hover:bg-rouge-clair">
                  {te.supprimer}
                </button>
              </div>
            </li>
          ))}
        </ul>
      )}

      {actifs > 0 && (
        <div className="flex flex-col gap-3 rounded-xl border border-vert/30 bg-vert-clair p-4">
          <p className="flex flex-wrap justify-between gap-2">
            <span>{te.masseSalariale}</span>
            <span className="font-semibold">{formatFcfa(masseSalariale(employes))}</span>
          </p>
          <button
            onClick={() => onDemander(te.questionCnps)}
            className="rounded-xl bg-vert px-5 py-2.5 font-semibold text-white hover:bg-vert-fonce"
          >
            {te.calculerCnps}
          </button>
          <p className="text-xs text-texte-doux">{te.confidentialite}</p>
        </div>
      )}
    </div>
  )
}
