import { useEffect, useRef, useState } from 'react'
import { chatApi } from '../api'

export default function AssistantPage() {
  const [messages, setMessages] = useState([])
  const [input, setInput] = useState('')
  const [conversationId, setConversationId] = useState(null)
  const [tools, setTools] = useState([])
  const [loading, setLoading] = useState(false)
  const endRef = useRef(null)

  useEffect(() => {
    chatApi.tools().then(setTools).catch(() => setTools([]))
  }, [])

  useEffect(() => {
    endRef.current?.scrollIntoView({ behavior: 'smooth' })
  }, [messages])

  const send = async (e) => {
    e.preventDefault()
    const question = input.trim()
    if (!question) return
    setMessages((m) => [...m, { role: 'user', text: question }])
    setInput('')
    setLoading(true)
    try {
      const res = await chatApi.send(conversationId, question)
      setConversationId(res.conversationId)
      setMessages((m) => [...m, { role: 'assistant', text: res.answer, tools: res.toolsUsed }])
    } catch (err) {
      setMessages((m) => [...m, { role: 'error', text: err.message }])
    } finally {
      setLoading(false)
    }
  }

  const reset = () => {
    setMessages([])
    setConversationId(null)
  }

  return (
    <>
      <h2>Assistant</h2>
      <p className="muted">
        L'assistant consulte les bénéficiaires et les virements à travers les serveurs MCP des services métier.
        Il n'a accès qu'à la partie lecture.
      </p>
      <div className="assistant-layout">
        <section className="panel chat">
          <div className="chat-log">
            {messages.length === 0 && (
              <p className="muted">
                Exemples de questions : « Quels sont mes bénéficiaires ? », « Quels virements sont en attente ? »,
                « Quel est le montant total envoyé à Sara Alaoui ? »
              </p>
            )}
            {messages.map((m, i) => (
              <div key={i} className={`chat-entry ${m.role}`}>
                <div className="chat-author">{m.role === 'user' ? 'Vous' : m.role === 'error' ? 'Erreur' : 'Assistant'}</div>
                <div className="chat-text">{m.text}</div>
                {m.tools && m.tools.length > 0 && (
                  <div className="muted small">Outils utilisés : {m.tools.join(', ')}</div>
                )}
              </div>
            ))}
            {loading && <p className="muted">Recherche en cours...</p>}
            <div ref={endRef} />
          </div>
          <form onSubmit={send} className="chat-form">
            <input value={input} onChange={(e) => setInput(e.target.value)} placeholder="Votre question" />
            <button type="submit" disabled={loading}>Envoyer</button>
            <button type="button" className="secondary" onClick={reset}>Nouvelle conversation</button>
          </form>
        </section>
        <aside className="panel">
          <h3>Outils MCP disponibles</h3>
          {tools.length === 0 && <p className="muted">Aucun outil disponible.</p>}
          <dl className="tools">
            {tools.map((t) => (
              <div key={t.name}>
                <dt>{t.name}</dt>
                <dd>{t.description}<br /><span className="muted small">{t.server}</span></dd>
              </div>
            ))}
          </dl>
        </aside>
      </div>
    </>
  )
}
