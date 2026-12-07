import { useEffect, useState } from 'react'
import { beneficiaryApi, transferApi, wait } from '../api'
import { formatAmount, formatDate, STATUS_LABELS, TYPE_LABELS } from '../format'
import Message from '../components/Message'
import EventHistory from '../components/EventHistory'

const EMPTY = { beneficiaryId: '', sourceRib: '', amount: '', description: '', type: 'NORMAL' }

export default function TransfersPage() {
  const [transfers, setTransfers] = useState([])
  const [beneficiaries, setBeneficiaries] = useState([])
  const [form, setForm] = useState(EMPTY)
  const [status, setStatus] = useState('')
  const [message, setMessage] = useState(null)
  const [history, setHistory] = useState(null)

  const load = async (s = status) => {
    try {
      setTransfers(await transferApi.list(s))
    } catch (e) {
      setMessage({ error: true, text: e.message })
    }
  }

  useEffect(() => {
    load('')
    beneficiaryApi.list().then(setBeneficiaries).catch(() => setBeneficiaries([]))
  }, [])

  const change = (e) => setForm({ ...form, [e.target.name]: e.target.value })

  const submit = async (e) => {
    e.preventDefault()
    try {
      await transferApi.create({ ...form, amount: Number(form.amount) })
      setMessage({ text: 'Virement enregistré.' })
      setForm({ ...EMPTY, sourceRib: form.sourceRib })
      await wait(400)
      load()
    } catch (err) {
      setMessage({ error: true, text: err.message })
    }
  }

  const act = async (label, action) => {
    try {
      await action()
      setMessage({ text: label })
      await wait(400)
      load()
    } catch (err) {
      setMessage({ error: true, text: err.message })
    }
  }

  const reject = (t) => {
    const reason = window.prompt('Motif du rejet')
    if (reason !== null) act('Virement rejeté.', () => transferApi.reject(t.id, reason))
  }

  const cancel = (t) => {
    const reason = window.prompt("Motif de l'annulation")
    if (reason !== null) act('Virement annulé.', () => transferApi.cancel(t.id, reason))
  }

  const showHistory = async (t) => {
    try {
      setHistory({ title: `Historique du virement ${t.id.slice(0, 8)}`, events: await transferApi.events(t.id) })
    } catch (err) {
      setMessage({ error: true, text: err.message })
    }
  }

  const filter = (s) => {
    setStatus(s)
    load(s)
  }

  return (
    <>
      <h2>Virements</h2>
      <p className="muted">
        Le montant doit être strictement supérieur à 100 DH et couvert par le solde du compte débité.
        Un virement instantané est exécuté dès sa création ; un virement normal reste en attente.
      </p>

      <section className="panel">
        <h3>Nouveau virement</h3>
        <form onSubmit={submit} className="grid-form">
          <label className="wide">
            Bénéficiaire
            <select name="beneficiaryId" value={form.beneficiaryId} onChange={change} required>
              <option value="">Choisir un bénéficiaire</option>
              {beneficiaries.map((b) => (
                <option key={b.id} value={b.id}>
                  {[b.prenom, b.nom].filter(Boolean).join(' ')} ({b.rib})
                </option>
              ))}
            </select>
          </label>
          <label className="wide">
            RIB du compte débité
            <input name="sourceRib" value={form.sourceRib} onChange={change} placeholder="24 chiffres" required />
          </label>
          <label>
            Montant (DH)
            <input name="amount" type="number" step="0.01" value={form.amount} onChange={change} required />
          </label>
          <label>
            Type
            <select name="type" value={form.type} onChange={change}>
              <option value="NORMAL">Normal</option>
              <option value="INSTANTANE">Instantané</option>
            </select>
          </label>
          <label className="wide">
            Description
            <input name="description" value={form.description} onChange={change} />
          </label>
          <div className="actions">
            <button type="submit">Émettre le virement</button>
          </div>
        </form>
        <Message message={message} />
      </section>

      <section className="panel">
        <div className="panel-header">
          <h3>Liste des virements ({transfers.length})</h3>
          <label className="inline-form">
            État
            <select value={status} onChange={(e) => filter(e.target.value)}>
              <option value="">Tous</option>
              {Object.entries(STATUS_LABELS).map(([k, v]) => (
                <option key={k} value={k}>{v}</option>
              ))}
            </select>
          </label>
        </div>
        <table>
          <thead>
            <tr>
              <th>Date</th>
              <th>Bénéficiaire</th>
              <th>Description</th>
              <th className="right">Montant</th>
              <th>Type</th>
              <th>État</th>
              <th></th>
            </tr>
          </thead>
          <tbody>
            {transfers.length === 0 && (
              <tr><td colSpan="7" className="muted">Aucun virement.</td></tr>
            )}
            {transfers.map((t) => (
              <tr key={t.id}>
                <td>{formatDate(t.date)}</td>
                <td>{t.beneficiaryName || t.beneficiaryId}</td>
                <td>{t.description}</td>
                <td className="right">{formatAmount(t.amount)}</td>
                <td>{TYPE_LABELS[t.type]}</td>
                <td>
                  <span className={`status status-${t.status.toLowerCase()}`}>{STATUS_LABELS[t.status]}</span>
                  {t.statusReason && <div className="muted small">{t.statusReason}</div>}
                </td>
                <td className="row-actions">
                  {t.status === 'PENDING' && (
                    <>
                      <button className="link" onClick={() => act('Virement exécuté.', () => transferApi.execute(t.id))}>Exécuter</button>
                      <button className="link" onClick={() => reject(t)}>Rejeter</button>
                      <button className="link danger" onClick={() => cancel(t)}>Annuler</button>
                    </>
                  )}
                  <button className="link" onClick={() => showHistory(t)}>Historique</button>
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
