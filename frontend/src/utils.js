export const TYPE_SUGGESTIONS = [
  'garrafa',
  'mochila',
  'roupa',
  'eletrônico',
  'documento',
  'chaveiro',
  'material escolar',
  'outro',
]

const STATUS_LABELS = {
  FOUND: 'Encontrado',
  AWAITING_PICKUP: 'Aguardando retirada',
  RETURNED: 'Devolvido',
  LOST: 'Perdido',
}

export function statusLabel(status) {
  return STATUS_LABELS[status] || status
}

export function today() {
  const d = new Date()
  const month = String(d.getMonth() + 1).padStart(2, '0')
  const day = String(d.getDate()).padStart(2, '0')
  return `${d.getFullYear()}-${month}-${day}`
}

export function formatDate(iso) {
  if (!iso) return ''
  const [year, month, day] = iso.split('-')
  return `${day}/${month}/${year}`
}