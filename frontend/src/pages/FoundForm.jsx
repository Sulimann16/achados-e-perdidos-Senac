import { useEffect, useState } from 'react'
import { createItem, describeImage } from '../api.js'
import ItemFields from '../components/ItemFields.jsx'
import { today } from '../utils.js'

const MAX_PHOTO_BYTES = 5 * 1024 * 1024
const PHOTO_TYPES = ['image/jpeg', 'image/png', 'image/webp']

export default function FoundForm() {
  const [form, setForm] = useState(() => ({
    name: '',
    description: '',
    type: '',
    color: '',
    location: '',
    foundDate: today(),
  }))
  const [photo, setPhoto] = useState(null)
  const [previewUrl, setPreviewUrl] = useState('')
  const [analyzing, setAnalyzing] = useState(false)
  const [aiError, setAiError] = useState('')
  const [aiUsed, setAiUsed] = useState(false)
  const [reviewed, setReviewed] = useState(false)
  const [saving, setSaving] = useState(false)
  const [error, setError] = useState('')

  useEffect(() => {
    return () => {
      if (previewUrl) URL.revokeObjectURL(previewUrl)
    }
  }, [previewUrl])

  function setField(field, value) {
    setForm((current) => ({ ...current, [field]: value }))
  }

  function handlePhoto(event) {
    const selected = event.target.files[0]
    setAiError('')
    setReviewed(false)

    if (!selected) {
      setPhoto(null)
      setPreviewUrl('')
      return
    }
    if (!PHOTO_TYPES.includes(selected.type)) {
      setAiError('Use uma foto JPEG, PNG ou WebP.')
      setPhoto(null)
      setPreviewUrl('')
      return
    }
    if (selected.size > MAX_PHOTO_BYTES) {
      setAiError('A foto deve ter no máximo 5 MB.')
      setPhoto(null)
      setPreviewUrl('')
      return
    }

    setPhoto(selected)
    setPreviewUrl(URL.createObjectURL(selected))
  }

  async function analyzePhoto() {
    if (!photo) return
    setAnalyzing(true)
    setAiError('')
    try {
      const result = await describeImage(photo)
      const brand =
        result.brand && !/identificad/i.test(result.brand)
          ? `Marca: ${result.brand}.`
          : ''
      const description = [result.description, brand].filter(Boolean).join(' ')

      setForm((current) => ({
        ...current,
        type: result.type || current.type,
        color: result.color || current.color,
        description: description || current.description,
      }))
      setAiUsed(true)
      setReviewed(false)
    } catch (err) {
      setAiError(err.message)
    } finally {
      setAnalyzing(false)
    }
  }

  async function handleSubmit(event) {
    event.preventDefault()
    setSaving(true)
    setError('')
    try {
      const created = await createItem('found', form)
      window.location.hash = `#/achados/${created.id}`
    } catch (err) {
      setError(err.message)
      setSaving(false)
    }
  }

  const blocked = saving || (aiUsed && !reviewed)

  return (
    <div className="panel">
      <h1>Achei um objeto</h1>

      <form onSubmit={handleSubmit}>
        <section className="ai-box">
          <h2>Foto do objeto (opcional)</h2>
          <p className="muted">
            Envie uma foto e a IA sugere tipo, cor e descrição. Você revisa
            tudo antes de salvar.
          </p>
          <input type="file" accept={PHOTO_TYPES.join(',')} onChange={handlePhoto} />

          {previewUrl && (
            <img
              className="preview"
              src={previewUrl}
              alt="Pré-visualização da foto do objeto"
            />
          )}

          {photo && (
            <button
              type="button"
              className="btn btn-accent"
              onClick={analyzePhoto}
              disabled={analyzing}
            >
              {analyzing ? 'Analisando...' : 'Analisar foto com IA'}
            </button>
          )}

          {aiError && <p className="alert alert-error">{aiError}</p>}
          {aiUsed && (
            <p className="alert alert-info">
              A IA preencheu os campos abaixo. Confira e corrija o que for
              preciso antes de salvar.
            </p>
          )}
        </section>

        <ItemFields
          form={form}
          onChange={setField}
          dateField="foundDate"
          dateLabel="Data em que foi encontrado"
          locationLabel="Local onde foi encontrado"
        />

        {aiUsed && (
          <label className="check">
            <input
              type="checkbox"
              checked={reviewed}
              onChange={(e) => setReviewed(e.target.checked)}
            />
            Revisei os dados sugeridos pela IA e confirmo que estão corretos.
          </label>
        )}

        {error && <p className="alert alert-error">{error}</p>}

        <button className="btn btn-primary" type="submit" disabled={blocked}>
          {saving ? 'Salvando...' : 'Salvar'}
        </button>
      </form>
    </div>
  )
}