const JSON_HEADERS = { 'Content-Type': 'application/json' }

async function request(path, options) {
  let response
  try {
    response = await fetch(path, options)
  } catch {
    throw new Error(
      'Não foi possível conectar ao servidor. Verifique se o backend está rodando.'
    )
  }

  if (!response.ok) {
    let message = 'Algo deu errado. Tente novamente.'
    try {
      const body = await response.json()
      if (body.message) message = body.message
    } catch {
      /* resposta sem JSON */
    }
    throw new Error(message)
  }

  return response.json()
}

// kind: 'found' (achados) ou 'lost' (perdidos)
function basePath(kind) {
  return kind === 'found' ? '/api/items' : '/api/lost-items'
}

export function listItems(kind, filters = {}) {
  const params = new URLSearchParams()
  Object.entries(filters).forEach(([key, value]) => {
    if (value && value.trim()) params.set(key, value.trim())
  })
  const query = params.toString()
  return request(`${basePath(kind)}${query ? `?${query}` : ''}`)
}

export function getItem(kind, id) {
  return request(`${basePath(kind)}/${id}`)
}

export function createItem(kind, data) {
  return request(basePath(kind), {
    method: 'POST',
    headers: JSON_HEADERS,
    body: JSON.stringify(data),
  })
}

export function updateStatus(id, status) {
  return request(`/api/items/${id}/status`, {
    method: 'PATCH',
    headers: JSON_HEADERS,
    body: JSON.stringify({ status }),
  })
}

export function createRequest(id, data) {
  return request(`/api/items/${id}/requests`, {
    method: 'POST',
    headers: JSON_HEADERS,
    body: JSON.stringify(data),
  })
}

export function countRequests(id) {
  return request(`/api/items/${id}/requests/count`)
}

export function describeImage(file) {
  const formData = new FormData()
  formData.append('image', file)
  return request('/api/ai/image-description', {
    method: 'POST',
    body: formData,
  })
}