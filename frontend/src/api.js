const BASE_URL = import.meta.env.VITE_API_URL || 'http://localhost:8080'

const BENEFICIARY = `${BASE_URL}/beneficiary-service`
const TRANSFER = `${BASE_URL}/transfer-service`
const CHATBOT = `${BASE_URL}/chat-bot-service`

async function request(url, options = {}) {
  const response = await fetch(url, {
    headers: { 'Content-Type': 'application/json' },
    ...options,
  })
  const text = await response.text()
  let data = null
  try {
    data = text ? JSON.parse(text) : null
  } catch {
    data = text
  }
  if (!response.ok) {
    const message = data && data.message ? data.message : `Erreur ${response.status}`
    throw new Error(message)
  }
  return data
}

export const beneficiaryApi = {
  list: (keyword) =>
    request(`${BENEFICIARY}/queries/beneficiaries${keyword ? `?keyword=${encodeURIComponent(keyword)}` : ''}`),
  create: (b) => request(`${BENEFICIARY}/commands/beneficiaries`, { method: 'POST', body: JSON.stringify(b) }),
  update: (id, b) => request(`${BENEFICIARY}/commands/beneficiaries/${id}`, { method: 'PUT', body: JSON.stringify(b) }),
  remove: (id) => request(`${BENEFICIARY}/commands/beneficiaries/${id}`, { method: 'DELETE' }),
  events: (id) => request(`${BENEFICIARY}/commands/beneficiaries/${id}/events`),
}

export const transferApi = {
  list: (status) => request(`${TRANSFER}/queries/transfers${status ? `?status=${status}` : ''}`),
  create: (t) => request(`${TRANSFER}/commands/transfers`, { method: 'POST', body: JSON.stringify(t) }),
  execute: (id) => request(`${TRANSFER}/commands/transfers/${id}/execute`, { method: 'PUT' }),
  reject: (id, reason) =>
    request(`${TRANSFER}/commands/transfers/${id}/reject`, { method: 'PUT', body: JSON.stringify({ reason }) }),
  cancel: (id, reason) =>
    request(`${TRANSFER}/commands/transfers/${id}/cancel`, { method: 'PUT', body: JSON.stringify({ reason }) }),
  events: (id) => request(`${TRANSFER}/commands/transfers/${id}/events`),
}

export const chatApi = {
  send: (conversationId, message) =>
    request(`${CHATBOT}/chat`, { method: 'POST', body: JSON.stringify({ conversationId, message }) }),
  tools: () => request(`${CHATBOT}/chat/tools`),
}

export const wait = (ms) => new Promise((resolve) => setTimeout(resolve, ms))
