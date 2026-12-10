import { TYPE_SUGGESTIONS } from '../utils.js'

export default function ItemFields({
  form,
  onChange,
  dateField,
  dateLabel,
  locationLabel,
}) {
  return (
    <div className="form-grid">
      <label className="field field-wide">
        <span>Nome do objeto *</span>
        <input
          type="text"
          value={form.name}
          onChange={(e) => onChange('name', e.target.value)}
          required
        />
      </label>

      <label className="field field-wide">
        <span>Descrição</span>
        <textarea
          rows={4}
          value={form.description}
          onChange={(e) => onChange('description', e.target.value)}
        />
      </label>

      <label className="field">
        <span>Tipo</span>
        <input
          type="text"
          list="type-options"
          value={form.type}
          onChange={(e) => onChange('type', e.target.value)}
        />
        <datalist id="type-options">
          {TYPE_SUGGESTIONS.map((t) => (
            <option key={t} value={t} />
          ))}
        </datalist>
      </label>

      <label className="field">
        <span>Cor</span>
        <input
          type="text"
          value={form.color}
          onChange={(e) => onChange('color', e.target.value)}
        />
      </label>

      <label className="field">
        <span>{locationLabel} *</span>
        <input
          type="text"
          value={form.location}
          onChange={(e) => onChange('location', e.target.value)}
          required
        />
      </label>

      <label className="field">
        <span>{dateLabel} *</span>
        <input
          type="date"
          value={form[dateField]}
          onChange={(e) => onChange(dateField, e.target.value)}
          required
        />
      </label>
    </div>
  )
}