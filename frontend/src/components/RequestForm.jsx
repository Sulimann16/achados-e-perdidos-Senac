import { useState } from 'react'
import { createRequest } from '../api.js'

export default function RequestForm({ itemId, onCreated }) {
  const [form, setForm] = useState({
    requesterName: '',
    requesterContact: '',
    message: '',
  })
  const [saving, setSaving] = useState(false)
  const [error, setError] = useState('')
  const [done, setDone] = useState(false)

  function setField(field, value) {
    setForm((current) => ({ ...current, [field]: value }))
  }

  async function handleSubmit(event) {
    event.preventDefault()
    setSaving(true)
    setError('')
    try {
      await createRequest(itemId, form)
      setDone(true)
      onCreated()
    } catch (err) {
      setError(err.message)
    } finally {
      setSaving(false)
    }
  }

  if (done) {
    return (
      <p className="alert alert-success">
        Pedido registrado! Quem estiver com o objeto poderá retornar o contato.
      </p>
    )
  }

  return (
    <form onSubmit={handleSubmit}>
      <div className="form-grid">
        <label className="field">
          <span>Seu nome *</span>
          <input
            type="text"
            value={form.requesterName}
            onChange={(e) => setField('requesterName', e.target.value)}
            required
          />
        </label>

        <label className="field">
          <span>Telefone ou e-mail *</span>
          <input
            type="text"
            value={form.requesterContact}
            onChange={(e) => setField('requesterContact', e.target.value)}
            required
          />
        </label>

        <label className="field field-wide">
          <span>Mensagem (opcional)</span>
          <textarea
            rows={3}
            value={form.message}
            onChange={(e) => setField('message', e.target.value)}
            placeholder="Ex.: tem um adesivo na tampa."
          />
        </label>
      </div>

      <p className="muted">
        Seu nome e contato não aparecem para outras pessoas.
      </p>

      {error && <p className="alert alert-error">{error}</p>}

      <button className="btn btn-primary" type="submit" disabled={saving}>
        {saving ? 'Enviando...' : 'Esse objeto é meu'}
      </button>
    </form>
  )
}