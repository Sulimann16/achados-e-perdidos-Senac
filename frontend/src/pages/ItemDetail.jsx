import { useEffect, useState } from 'react'
import { countRequests, getItem, updateStatus } from '../api.js'
import RequestForm from '../components/RequestForm.jsx'
import StatusBadge from '../components/StatusBadge.jsx'
import { formatDate } from '../utils.js'

const NEXT_STATUS = {
  FOUND: [
    { status: 'AWAITING_PICKUP', label: 'Marcar como aguardando retirada' },
  ],
  AWAITING_PICKUP: [
    { status: 'RETURNED', label: 'Marcar como devolvido' },
    { status: 'FOUND', label: 'Voltar para encontrado' },
  ],
  RETURNED: [],
}

export default function ItemDetail({ kind, id }) {
  const [state, setState] = useState({
    loading: true,
    item: null,
    count: 0,
    error: '',
  })
  const [busy, setBusy] = useState(false)
  const [actionError, setActionError] = useState('')

  useEffect(() => {
    let cancelled = false
    const loadItem = getItem(kind, id)
    const loadCount =
      kind === 'found' ? countRequests(id) : Promise.resolve({ count: 0 })

    Promise.all([loadItem, loadCount])
      .then(([item, counter]) => {
        if (!cancelled) {
          setState({ loading: false, item, count: counter.count, error: '' })
        }
      })
      .catch((err) => {
        if (!cancelled) {
          setState({ loading: false, item: null, count: 0, error: err.message })
        }
      })
    return () => {
      cancelled = true
    }
  }, [kind, id])

  async function changeStatus(next) {
    setBusy(true)
    setActionError('')
    try {
      const updated = await updateStatus(id, next)
      setState((current) => ({ ...current, item: updated }))
    } catch (err) {
      setActionError(err.message)
    } finally {
      setBusy(false)
    }
  }

  if (state.loading) return <p className="muted">Carregando...</p>

  if (state.error) {
    return (
      <div className="panel">
        <p className="alert alert-error">{state.error}</p>
        <a href="#/buscar">Voltar para a busca</a>
      </div>
    )
  }

  const { item, count } = state
  const date = kind === 'found' ? item.foundDate : item.lostDate
  const actions = kind === 'found' ? NEXT_STATUS[item.status] || [] : []

  return (
    <>
      <p><a href="#/buscar">← Voltar para a busca</a></p>

      <div className="panel">
        <div className="card-top">
          <h1>{item.name}</h1>
          <StatusBadge status={item.status} />
        </div>

        {item.description && <p>{item.description}</p>}

        <dl className="details">
          <div>
            <dt>{kind === 'found' ? 'Encontrado em' : 'Perdido em'}</dt>
            <dd>{item.location}</dd>
          </div>
          <div>
            <dt>Data</dt>
            <dd>{formatDate(date)}</dd>
          </div>
          {item.type && (
            <div>
              <dt>Tipo</dt>
              <dd>{item.type}</dd>
            </div>
          )}
          {item.color && (
            <div>
              <dt>Cor</dt>
              <dd>{item.color}</dd>
            </div>
          )}
        </dl>
      </div>

      {kind === 'found' && item.status !== 'RETURNED' && (
        <div className="panel">
          <h2>Esse objeto é seu?</h2>
          <p className="muted">
            {count === 0
              ? 'Ninguém pediu este objeto ainda.'
              : `${count} pessoa(s) já pediram este objeto.`}
          </p>
          <RequestForm
            itemId={id}
            onCreated={() =>
              setState((current) => ({ ...current, count: current.count + 1 }))
            }
          />
        </div>
      )}

      {actions.length > 0 && (
        <div className="panel">
          <h2>Atualizar situação</h2>
          {actionError && <p className="alert alert-error">{actionError}</p>}
          <div className="actions">
            {actions.map((action) => (
              <button
                key={action.status}
                type="button"
                className="btn btn-ghost"
                disabled={busy}
                onClick={() => changeStatus(action.status)}
              >
                {action.label}
              </button>
            ))}
          </div>
        </div>
      )}

      {kind === 'found' && item.status === 'RETURNED' && (
        <p className="alert alert-success">Este objeto já foi devolvido.</p>
      )}
    </>
  )
}