import { QueryClient, QueryClientProvider } from '@tanstack/react-query'
import { act, cleanup, renderHook, waitFor } from '@testing-library/react'
import type { ReactNode } from 'react'
import { afterEach, describe, expect, it, vi } from 'vitest'
import { ApiRequestError } from '../api/ApiRequestError'
import type { TourRequest, TourResponse } from './types'
import { useCompareTour } from './useCompareTour'

afterEach(() => {
  cleanup()
  vi.unstubAllGlobals()
})

const request: TourRequest = {
  depot: 'A',
  destinations: ['B'],
  distances: [
    [0, 10],
    [10, 0],
  ],
}

const response: TourResponse = {
  depot: 'A',
  results: [
    {
      strategy: 'BRUTE_FORCE',
      status: 'SOLVED',
      tour: ['A', 'B', 'A'],
      totalDistance: 20,
      elapsedMillis: 0.01,
      legs: [
        { from: 'A', to: 'B', distance: 10 },
        { from: 'B', to: 'A', distance: 10 },
      ],
    },
  ],
}

function jsonResponse(body: unknown, status = 200) {
  return new Response(JSON.stringify(body), {
    status,
    headers: { 'Content-Type': 'application/json' },
  })
}

function createWrapper() {
  const queryClient = new QueryClient({
    defaultOptions: { mutations: { retry: false } },
  })
  return function Wrapper({ children }: { children: ReactNode }) {
    return <QueryClientProvider client={queryClient}>{children}</QueryClientProvider>
  }
}

describe('useCompareTour', () => {
  it('lanza la comparación y expone la respuesta como mutación', async () => {
    vi.stubGlobal('fetch', vi.fn(async () => jsonResponse(response)))
    const { result } = renderHook(() => useCompareTour(), { wrapper: createWrapper() })

    act(() => {
      result.current.mutate(request)
    })

    await waitFor(() => expect(result.current.isSuccess).toBe(true))
    expect(result.current.data).toEqual(response)
  })

  it('expone el ApiRequestError del 400 para que la vista lo explique', async () => {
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
    const { result } = renderHook(() => useCompareTour(), { wrapper: createWrapper() })

    act(() => {
      result.current.mutate(request)
    })

    await waitFor(() => expect(result.current.isError).toBe(true))
    expect(result.current.error).toBeInstanceOf(ApiRequestError)
    expect(result.current.error).toMatchObject({
      code: 'NEGATIVE_DISTANCE',
      details: { from: 'A', to: 'B', distance: -1 },
    })
  })
})
