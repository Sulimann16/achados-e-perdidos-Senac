import StatusBadge from './StatusBadge.jsx'
import { formatDate } from '../utils.js'

export default function ItemCard({ item, kind }) {
  const date = kind === 'found' ? item.foundDate : item.lostDate
  const path = kind === 'found' ? 'achados' : 'perdidos'

  return (
    <a className="card" href={`#/${path}/${item.id}`}>
      <div className="card-top">
        <h3>{item.name}</h3>
        <StatusBadge status={item.status} />
      </div>
      {item.description && <p className="card-text">{item.description}</p>}
      <ul className="card-meta">
        <li>📍 {item.location}</li>
        <li>📅 {formatDate(date)}</li>
        {item.type && <li>🏷️ {item.type}</li>}
        {item.color && <li>🎨 {item.color}</li>}
      </ul>
    </a>
  )
}