import { formatDate } from '../format'

export default function EventHistory({ title, events, onClose }) {
  return (
    <section className="panel">
      <div className="panel-header">
        <h3>{title}</h3>
        <button className="link" onClick={onClose}>Fermer</button>
      </div>
      <p className="muted">Événements lus dans l'Event Store (Axon Server), dans l'ordre de leur séquence.</p>
      <table>
        <thead>
          <tr>
            <th>N°</th>
            <th>Événement</th>
            <th>Date</th>
            <th>Contenu</th>
          </tr>
        </thead>
        <tbody>
          {events.map((e) => (
            <tr key={e.sequence}>
              <td>{e.sequence}</td>
              <td>{e.type}</td>
              <td>{formatDate(e.timestamp)}</td>
              <td><code>{JSON.stringify(e.payload)}</code></td>
            </tr>
          ))}
        </tbody>
      </table>
    </section>
  )
}
