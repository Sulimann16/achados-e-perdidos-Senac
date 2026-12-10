import { useEffect, useState } from 'react'
import Home from './pages/Home.jsx'
import Search from './pages/Search.jsx'
import FoundForm from './pages/FoundForm.jsx'
import LostForm from './pages/LostForm.jsx'
import ItemDetail from './pages/ItemDetail.jsx'

function currentRoute() {
  return window.location.hash.replace(/^#/, '') || '/'
}

const NAV = [
  { href: '#/', route: '/', label: 'Início' },
  { href: '#/buscar', route: '/buscar', label: 'Buscar' },
  { href: '#/achado/novo', route: '/achado/novo', label: 'Achei um objeto' },
  { href: '#/perdido/novo', route: '/perdido/novo', label: 'Perdi um objeto' },
]

export default function App() {
  const [route, setRoute] = useState(currentRoute())

  useEffect(() => {
    function onChange() {
      setRoute(currentRoute())
      window.scrollTo(0, 0)
    }
    window.addEventListener('hashchange', onChange)
    return () => window.removeEventListener('hashchange', onChange)
  }, [])

  const detail = route.match(/^\/(achados|perdidos)\/(\d+)$/)

  let page
  if (route === '/') {
    page = <Home />
  } else if (route === '/buscar') {
    page = <Search />
  } else if (route === '/achado/novo') {
    page = <FoundForm />
  } else if (route === '/perdido/novo') {
    page = <LostForm />
  } else if (detail) {
    page = (
      <ItemDetail
        key={route}
        kind={detail[1] === 'achados' ? 'found' : 'lost'}
        id={detail[2]}
      />
    )
  } else {
    page = (
      <div className="panel">
        <h1>Página não encontrada</h1>
        <p><a href="#/">Voltar ao início</a></p>
      </div>
    )
  }

  return (
    <>
      <header className="header">
        <div className="container header-inner">
          <a className="brand" href="#/">Achados e Perdidos</a>
          <nav className="nav">
            {NAV.map((link) => (
              <a
                key={link.route}
                href={link.href}
                className={route === link.route ? 'active' : ''}
              >
                {link.label}
              </a>
            ))}
          </nav>
        </div>
      </header>
      <main className="container">{page}</main>
    </>
  )
}