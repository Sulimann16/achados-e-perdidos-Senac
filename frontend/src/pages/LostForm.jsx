import { useState } from 'react'
import { createItem } from '../api.js'
import ItemFields from '../components/ItemFields.jsx'
import { today } from '../utils.js'

export default function LostForm() {
  const [form, setForm] = useState(() => ({
    name: '',
    description: '',
    type: '',
    color: '',
    location: '',
    lostDate: today(),
  }))
  const [saving, setSaving] = useState(false)
  const [error, setError] = useState('')

  function setField(field, value) {
    setForm((current) => ({ ...current, [field]: value }))
  }

  async function handleSubmit(event) {
    event.preventDefault()
    setSaving(true)
    setError('')
    try {
      const created = await createItem('lost', form)
      window.location.hash = `#/perdidos/${created.id}`
    } catch (err) {
      setError(err.message)
      setSaving(false)
    }
  }

  return (
    <div className="panel">
      <h1>Perdi um objeto</h1>
      <p className="muted">
        Descreva o que você perdeu. Quanto mais detalhes, mais fácil de encontrar.
      </p>

      <form onSubmit={handleSubmit}>
        <ItemFields
          form={form}
          onChange={setField}
          dateField="lostDate"
          dateLabel="Data da perda"
          locationLabel="Local aproximado da perda"
        />

        {error && <p className="alert alert-error">{error}</p>}

        <button className="btn btn-primary" type="submit" disabled={saving}>
          {saving ? 'Salvando...' : 'Registrar'}
        </button>
      </form>
    </div>
  )
}