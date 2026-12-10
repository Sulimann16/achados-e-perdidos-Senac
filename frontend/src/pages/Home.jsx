import { useEffect, useState } from 'react'
import { listItems } from '../api.js'
import ItemCard from '../components/ItemCard.jsx'

export default function Home() {
  const [state, setState] = useState({ loading: true, items: [], error: '' })

  useEffect(() => {
    let cancelled = false
    listItems('found', { status: 'FOUND' })
      .then((items) => {
        if (!cancelled) setState({ loading: false, items: items.slice(0, 6), error: '' })
      })
      .catch((err) => {
        if (!cancelled) setState({ loading: false, items: [], error: err.message })
      })
    return () => {
      cancelled = true
    }
  }, [])

  return (
    <>
      <section className="hero">
        <h1>Perdeu ou achou alguma coisa?</h1>
        <p>
          Registre objetos encontrados, avise que perdeu algo e procure
          pelo que já foi entregue.
        </p>
        <div className="hero-actions">
          <a className="btn btn-accent" href="#/achado/novo">Achei um objeto</a>
          <a className="btn btn-light" href="#/perdido/novo">Perdi um objeto</a>
          <a className="btn btn-light" href="#/buscar">Buscar</a>
        </div>
      </section>

      <h2>Encontrados recentemente</h2>
      {state.loading && <p className="muted">Carregando...</p>}
      {state.error && <p className="alert alert-error">{state.error}</p>}
      {!state.loading && !state.error && state.items.length === 0 && (
        <p className="muted">Nenhum objeto cadastrado ainda.</p>
      )}
      <div className="grid">
        {state.items.map((item) => (
          <ItemCard key={item.id} item={item} kind="found" />
        ))}
      </div>
    </>
  )
}