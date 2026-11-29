import { afterEach, describe, expect, it, vi } from 'vitest'
import { ApiRequestError, postShortestPath, toShortestPathRequest } from './api'
import type { GraphData } from './types'

afterEach(() => {
  vi.unstubAllGlobals()
})

const graph: GraphData = {
  nodes: [
    { id: 'A', x: 20, y: 20 },
    { id: 'B', x: 80, y: 20 },
  ],
  edges: [{ from: 'A', to: 'B', weight: 4 }],
}

function jsonResponse(body: unknown, status = 200) {
  return new Response(JSON.stringify(body), {
    status,
    headers: { 'Content-Type': 'application/json' },
  })
}

describe('cliente de la API (contracts/api.md)', () => {
  it('envía exactamente el JSON del contrato y devuelve SOLVED', async () => {
    const fetchMock = vi.fn(async () =>
      jsonResponse({ status: 'SOLVED', path: ['A', 'B'], totalCost: 4 }),
    )
    vi.stubGlobal('fetch', fetchMock)

    const result = await postShortestPath(toShortestPathRequest(graph, 'A', 'B'))

    // Las coordenadas son solo del editor: no viajan al backend.
    expect(fetchMock).toHaveBeenCalledWith(
      '/api/graph/shortest-path',
      expect.objectContaining({
        method: 'POST',
        body: JSON.stringify({
          nodes: ['A', 'B'],
          edges: [{ from: 'A', to: 'B', weight: 4 }],
          origin: 'A',
          destination: 'B',
        }),
      }),
    )
    expect(result).toEqual({ status: 'SOLVED', path: ['A', 'B'], totalCost: 4 })
  })

  it('trata NO_PATH como dato válido, no como error', async () => {
    vi.stubGlobal(
      'fetch',
      vi.fn(async () =>
        jsonResponse({
          status: 'NO_PATH',
          path: [],
          totalCost: 0,
          reason: 'No existe camino entre A y B: pertenecen a componentes desconectadas.',
        }),
      ),
    )

    const result = await postShortestPath(toShortestPathRequest(graph, 'A', 'B'))

    expect(result.status).toBe('NO_PATH')
    if (result.status === 'NO_PATH') {
      expect(result.reason).toContain('No existe camino')
    }
  })

  it('conserva código, mensaje y details de un 400', async () => {
    vi.stubGlobal(
      'fetch',
      vi.fn(async () =>
        jsonResponse(
          {
            error: 'NEGATIVE_WEIGHT',
            message: 'La arista A-B tiene peso -3. Los pesos deben ser >= 0.',
            details: { from: 'A', to: 'B', weight: -3 },
          },
          400,
        ),
      ),
    )

    const request = postShortestPath(toShortestPathRequest(graph, 'A', 'B'))
    await expect(request).rejects.toBeInstanceOf(ApiRequestError)
    await expect(request).rejects.toMatchObject({
      code: 'NEGATIVE_WEIGHT',
      message: 'La arista A-B tiene peso -3. Los pesos deben ser >= 0.',
      details: { from: 'A', to: 'B', weight: -3 },
    })
  })
})
