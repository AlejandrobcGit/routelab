import { afterEach, describe, expect, it, vi } from 'vitest'
import { ApiRequestError } from '../api/ApiRequestError'
import { postCompareTour } from './api'
import type { TourRequest, TourResponse } from './types'

afterEach(() => {
  vi.unstubAllGlobals()
})

const request: TourRequest = {
  depot: 'A',
  destinations: ['B', 'C', 'D'],
  distances: [
    [0, 10, 15, 20],
    [10, 0, 35, 25],
    [15, 35, 0, 30],
    [20, 25, 30, 0],
  ],
}

const referenceResponse: TourResponse = {
  depot: 'A',
  results: [
    {
      strategy: 'BRUTE_FORCE',
      status: 'SOLVED',
      tour: ['A', 'B', 'D', 'C', 'A'],
      totalDistance: 80,
      elapsedMillis: 0.4,
      legs: [
        { from: 'A', to: 'B', distance: 10 },
        { from: 'B', to: 'D', distance: 25 },
        { from: 'D', to: 'C', distance: 30 },
        { from: 'C', to: 'A', distance: 15 },
      ],
    },
    {
      strategy: 'NEAREST_NEIGHBOR',
      status: 'SOLVED',
      tour: ['A', 'B', 'D', 'C', 'A'],
      totalDistance: 80,
      elapsedMillis: 0.03,
      legs: [],
    },
    {
      strategy: 'NEAREST_NEIGHBOR_TWO_OPT',
      status: 'SOLVED',
      tour: ['A', 'B', 'D', 'C', 'A'],
      totalDistance: 80,
      elapsedMillis: 0.05,
      legs: [],
    },
  ],
}

function jsonResponse(body: unknown, status = 200) {
  return new Response(JSON.stringify(body), {
    status,
    headers: { 'Content-Type': 'application/json' },
  })
}

describe('cliente de la API de comparación (contracts/api.md)', () => {
  it('envía exactamente la instancia del contrato y devuelve las tres estrategias', async () => {
    const fetchMock = vi.fn(async () => jsonResponse(referenceResponse))
    vi.stubGlobal('fetch', fetchMock)

    const result = await postCompareTour(request)

    expect(fetchMock).toHaveBeenCalledWith(
      '/api/tour/compare',
      expect.objectContaining({
        method: 'POST',
        body: JSON.stringify({
          depot: 'A',
          destinations: ['B', 'C', 'D'],
          distances: [
            [0, 10, 15, 20],
            [10, 0, 35, 25],
            [15, 35, 0, 30],
            [20, 25, 30, 0],
          ],
        }),
      }),
    )
    expect(result).toEqual(referenceResponse)
  })

  it('trata una fila REJECTED como dato válido con su motivo y details', async () => {
    vi.stubGlobal(
      'fetch',
      vi.fn(async () =>
        jsonResponse({
          depot: 'A',
          results: [
            {
              strategy: 'BRUTE_FORCE',
              status: 'REJECTED',
              tour: null,
              totalDistance: 0,
              elapsedMillis: 0,
              legs: [],
              reason: 'La fuerza bruta admite como máximo 10 destinos; la instancia tiene 11.',
              details: { destinations: 11, limit: 10 },
            },
          ],
        }),
      ),
    )

    const result = await postCompareTour(request)
    const rejected = result.results[0]

    expect(rejected.status).toBe('REJECTED')
    if (rejected.status === 'REJECTED') {
      expect(rejected.tour).toBeNull()
      expect(rejected.reason).toContain('10')
      expect(rejected.details).toEqual({ destinations: 11, limit: 10 })
    }
  })

  it('conserva código, mensaje y details de un 400', async () => {
    vi.stubGlobal(
      'fetch',
      vi.fn(async () =>
        jsonResponse(
          {
            error: 'NEGATIVE_DISTANCE',
            message: 'La distancia A-B es -1; debe ser >= 0.',
            details: { from: 'A', to: 'B', distance: -1 },
          },
          400,
        ),
      ),
    )

    const result = postCompareTour(request)

    await expect(result).rejects.toBeInstanceOf(ApiRequestError)
    await expect(result).rejects.toMatchObject({
      code: 'NEGATIVE_DISTANCE',
      message: 'La distancia A-B es -1; debe ser >= 0.',
      details: { from: 'A', to: 'B', distance: -1 },
    })
  })

  it('propaga los fallos de red sin disfrazarlos de ApiRequestError', async () => {
    const networkError = new Error('Failed to fetch')
    vi.stubGlobal(
      'fetch',
      vi.fn(async () => {
        throw networkError
      }),
    )

    await expect(postCompareTour(request)).rejects.toBe(networkError)
  })
})
