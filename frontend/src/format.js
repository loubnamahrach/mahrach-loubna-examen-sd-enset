export const formatAmount = (value) =>
  value == null
    ? ''
    : new Intl.NumberFormat('fr-MA', { minimumFractionDigits: 2, maximumFractionDigits: 2 }).format(value) + ' DH'

export const formatDate = (value) =>
  value ? new Date(value).toLocaleString('fr-FR', { dateStyle: 'short', timeStyle: 'short' }) : ''

export const formatRib = (rib) => (rib ? rib.replace(/^(\d{3})(\d{3})(\d{16})(\d{2})$/, '$1 $2 $3 $4') : '')

export const STATUS_LABELS = {
  PENDING: 'En attente',
  EXECUTED: 'Exécuté',
  REJECTED: 'Rejeté',
  CANCELED: 'Annulé',
}

export const TYPE_LABELS = {
  PHYSIQUE: 'Personne physique',
  MORALE: 'Personne morale',
  NORMAL: 'Normal',
  INSTANTANE: 'Instantané',
}
