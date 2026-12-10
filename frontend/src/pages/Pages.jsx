import { useEffect, useState } from 'react'
import { listItems } from '../api.js'
import ItemCard from '../components/ItemCard.jsx'
import { TYPE_SUGGESTIONS } from '../utils.js'

const EMPTY = { search: '', location: '', type: '', color: '', status: '' }

export default function Search() {
  const [kind, setKind] = useState('found')
  const [draft, setDraft] = useState(EMPTY)
  const [applied, setApplied] = useState(EMPTY)
  const [result, setResult] = useState({ key: '', items: [], error: '' })

  const requestKey = JSON.stringify([kind, applied])

  useEffect(() => {
    let cancelled = false
    listItems(kind, applied)
      .then((items) => {
        if (!cancelled) setResult({ key: requestKey, items, error: '' })
      })
      .catch((err) => {
        if (!cancelled) setResult({ key: requestKey, items: [], error: err.message })
      })
    return () => {
      cancelled = true
    }
  }, [kind, applied, requestKey])

  const loading = result.key !== requestKey

  function setField(field, value) {
    setDraft((current) => ({ ...current, [field]: value }))
  }

  function changeKind(next) {
    setKind(next)
    setDraft((current) => ({ ...current, status: '' }))
    setApplied((current) => ({ ...current, status: '' }))
  }

  function handleSubmit(event) {
    event.preventDefault()
    setApplied(draft)
  }

  function clearFilters() {
    setDraft(EMPTY)
    setApplied(EMPTY)
  }

  return (
    <>
      <h1>Buscar objetos</h1>

      <div className="tabs">
        <button
          type="button"
          className={kind === 'found' ? 'tab active' : 'tab'}
          onClick={() => changeKind('found')}
        >
          Encontrados
        </button>
        <button
          type="button"
          className={kind === 'lost' ? 'tab active' : 'tab'}
          onClick={() => changeKind('lost')}
        >
          Perdidos
        </button>
      </div>

      <form className="panel filters" onSubmit={handleSubmit}>
        <div className="form-grid">
          <label className="field field-wide">
            <span>Buscar por nome ou descrição</span>
            <input
              type="text"
              value={draft.search}
              onChange={(e) => setField('search', e.target.value)}
              placeholder="Ex.: garrafa azul"
            />
          </label>

          <label className="field">
            <span>Local</span>
            <input
              type="text"
              value={draft.location}
              onChange={(e) => setField('location', e.target.value)}
            />
          </label>

          <label className="field">
            <span>Tipo</span>
            <input
              type="text"
              list="search-type-options"
              value={draft.type}
              onChange={(e) => setField('type', e.target.value)}
            />
            <datalist id="search-type-options">
              {TYPE_SUGGESTIONS.map((t) => (
                <option key={t} value={t} />
              ))}
            </datalist>
          </label>

          <label className="field">
            <span>Cor</span>
            <input
              type="text"
              value={draft.color}
              onChange={(e) => setField('color', e.target.value)}
            />
          </label>

          {kind === 'found' && (
            <label className="field">
              <span>Situação</span>
              <select
                value={draft.status}
                onChange={(e) => setField('status', e.target.value)}
              >
                <option value="">Todas</option>
                <option value="FOUND">Encontrado</option>
                <option value="AWAITING_PICKUP">Aguardando retirada</option>
                <option value="RETURNED">Devolvido</option>
              </select>
            </label>
          )}
        </div>

        <div className="actions">
          <button className="btn btn-primary" type="submit">Buscar</button>
          <button className="btn btn-ghost" type="button" onClick={clearFilters}>
            Limpar filtros
          </button>
        </div>
      </form>

      {loading && <p className="muted">Carregando...</p>}
      {!loading && result.error && (
        <p className="alert alert-error">{result.error}</p>
      )}
      {!loading && !result.error && (
        <>
          <p className="muted">{result.items.length} resultado(s)</p>
          {result.items.length === 0 && (
            <p>Nada encontrado com esses filtros.</p>
          )}
          <div className="grid">
            {result.items.map((item) => (
              <ItemCard key={item.id} item={item} kind={kind} />
            ))}
          </div>
        </>
      )}
    </>
  )
}