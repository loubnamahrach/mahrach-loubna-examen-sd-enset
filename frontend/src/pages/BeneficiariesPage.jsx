import { useEffect, useState } from 'react'
import { beneficiaryApi, wait } from '../api'
import { formatDate, formatRib, TYPE_LABELS } from '../format'
import Message from '../components/Message'
import EventHistory from '../components/EventHistory'

const EMPTY = { nom: '', prenom: '', rib: '', type: 'PHYSIQUE' }

export default function BeneficiariesPage() {
  const [beneficiaries, setBeneficiaries] = useState([])
  const [form, setForm] = useState(EMPTY)
  const [editingId, setEditingId] = useState(null)
  const [keyword, setKeyword] = useState('')
  const [message, setMessage] = useState(null)
  const [history, setHistory] = useState(null)

  const load = async (kw = keyword) => {
    try {
      setBeneficiaries(await beneficiaryApi.list(kw))
    } catch (e) {
      setMessage({ error: true, text: e.message })
    }
  }

  useEffect(() => {
    load('')
  }, [])

  const change = (e) => setForm({ ...form, [e.target.name]: e.target.value })

  const submit = async (e) => {
    e.preventDefault()
    try {
      if (editingId) {
        await beneficiaryApi.update(editingId, form)
        setMessage({ text: 'Bénéficiaire modifié.' })
      } else {
        await beneficiaryApi.create(form)
        setMessage({ text: 'Bénéficiaire enregistré.' })
      }
      setForm(EMPTY)
      setEditingId(null)
      await wait(400)
      load()
    } catch (err) {
      setMessage({ error: true, text: err.message })
    }
  }

  const edit = (b) => {
    setEditingId(b.id)
    setForm({ nom: b.nom || '', prenom: b.prenom || '', rib: b.rib || '', type: b.type })
    setMessage(null)
  }

  const remove = async (b) => {
    if (!window.confirm(`Supprimer le bénéficiaire ${b.nom} ?`)) return
    try {
      await beneficiaryApi.remove(b.id)
      setMessage({ text: 'Bénéficiaire supprimé.' })
      await wait(400)
      load()
    } catch (err) {
      setMessage({ error: true, text: err.message })
    }
  }

  const showHistory = async (b) => {
    try {
      setHistory({ title: `Historique de ${[b.prenom, b.nom].filter(Boolean).join(' ')}`, events: await beneficiaryApi.events(b.id) })
    } catch (err) {
      setMessage({ error: true, text: err.message })
    }
  }

  return (
    <>
      <h2>Bénéficiaires</h2>
      <p className="muted">
        Un bénéficiaire est identifié par son nom, son prénom, son RIB (24 chiffres) et son type de personne.
        Le RIB est contrôlé lors de l'enregistrement.
      </p>

      <section className="panel">
        <h3>{editingId ? 'Modifier le bénéficiaire' : 'Nouveau bénéficiaire'}</h3>
        <form onSubmit={submit} className="grid-form">
          <label>
            Nom
            <input name="nom" value={form.nom} onChange={change} required />
          </label>
          <label>
            Prénom
            <input name="prenom" value={form.prenom} onChange={change} />
          </label>
          <label className="wide">
            RIB
            <input name="rib" value={form.rib} onChange={change} placeholder="24 chiffres" required />
          </label>
          <label>
            Type de personne
            <select name="type" value={form.type} onChange={change}>
              <option value="PHYSIQUE">Personne physique</option>
              <option value="MORALE">Personne morale</option>
            </select>
          </label>
          <div className="actions">
            <button type="submit">{editingId ? 'Enregistrer les modifications' : 'Ajouter'}</button>
            {editingId && (
              <button type="button" className="secondary" onClick={() => { setEditingId(null); setForm(EMPTY) }}>
                Annuler
              </button>
            )}
          </div>
        </form>
        <Message message={message} />
      </section>

      <section className="panel">
        <div className="panel-header">
          <h3>Liste des bénéficiaires ({beneficiaries.length})</h3>
          <form onSubmit={(e) => { e.preventDefault(); load() }} className="inline-form">
            <input value={keyword} onChange={(e) => setKeyword(e.target.value)} placeholder="Rechercher par nom" />
            <button type="submit" className="secondary">Rechercher</button>
          </form>
        </div>
        <table>
          <thead>
            <tr>
              <th>Nom</th>
              <th>Prénom</th>
              <th>RIB</th>
              <th>Type</th>
              <th>Créé le</th>
              <th></th>
            </tr>
          </thead>
          <tbody>
            {beneficiaries.length === 0 && (
              <tr><td colSpan="6" className="muted">Aucun bénéficiaire.</td></tr>
            )}
            {beneficiaries.map((b) => (
              <tr key={b.id}>
                <td>{b.nom}</td>
                <td>{b.prenom}</td>
                <td className="mono">{formatRib(b.rib)}</td>
                <td>{TYPE_LABELS[b.type]}</td>
                <td>{formatDate(b.createdAt)}</td>
                <td className="row-actions">
                  <button className="link" onClick={() => edit(b)}>Modifier</button>
                  <button className="link" onClick={() => showHistory(b)}>Historique</button>
                  <button className="link danger" onClick={() => remove(b)}>Supprimer</button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </section>

      {history && <EventHistory {...history} onClose={() => setHistory(null)} />}
    </>
  )
}
