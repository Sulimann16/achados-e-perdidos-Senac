import { statusLabel } from '../utils.js'

export default function StatusBadge({ status }) {
  return (
    <span className={`badge badge-${String(status).toLowerCase()}`}>
      {statusLabel(status)}
    </span>
  )
}