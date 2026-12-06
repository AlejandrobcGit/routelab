import { cleanup, fireEvent, render, screen, waitFor, within } from '@testing-library/react'
import { afterEach, describe, expect, it, vi } from 'vitest'
import App from '../App'

afterEach(() => {
  cleanup()
  vi.unstubAllGlobals()
})

const referenceResponse = {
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
      legs: [
        { from: 'A', to: 'B', distance: 10 },
        { from: 'B', to: 'D', distance: 25 },
        { from: 'D', to: 'C', distance: 30 },
        { from: 'C', to: 'A', distance: 15 },
      ],
    },
    {
      strategy: 'NEAREST_NEIGHBOR_TWO_OPT',
      status: 'SOLVED',
      tour: ['A', 'B', 'D', 'C', 'A'],
      totalDistance: 80,
      elapsedMillis: 0.05,
      legs: [
        { from: 'A', to: 'B', distance: 10 },
        { from: 'B', to: 'D', distance: 25 },
        { from: 'D', to: 'C', distance: 30 },
        { from: 'C', to: 'A', distance: 15 },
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

function openTour() {
  fireEvent.click(screen.getByRole('button', { name: 'Tour' }))
}

function setDepot(name: string) {
  fireEvent.change(screen.getByLabelText('Depósito'), { target: { value: name } })
}

function addDestination() {
  fireEvent.click(screen.getByRole('button', { name: 'Añadir destino' }))
}

function fillReferenceMatrix() {
  setDepot('A')
  addDestination()
  addDestination()
  addDestination()
  const values: [string, string, string][] = [
    ['A', 'B', '10'],
    ['A', 'C', '15'],
    ['A', 'D', '20'],
    ['B', 'C', '35'],
    ['B', 'D', '25'],
    ['C', 'D', '30'],
  ]
  for (const [from, to, value] of values) {
    fireEvent.change(screen.getByLabelText(`Distancia ${from}-${to}`), {
      target: { value },
    })
  }
}

function prepareSingleDestination() {
  setDepot('A')
  addDestination()
  fireEvent.change(screen.getByLabelText('Distancia A-B'), { target: { value: '10' } })
}

describe('vista Tour en App (RF-6, CA-6)', () => {
  it('con la instancia vacía indica qué falta y deshabilita Comparar', () => {
    render(<App />)
    openTour()

    expect(screen.getByText('Falta el depósito para comparar.')).toBeTruthy()
    expect(
      screen.getByRole('button', { name: 'Comparar' }).hasAttribute('disabled'),
    ).toBe(true)
  })

  it('alterna Graph/Tour y compone editor, comparación y tramos', async () => {
    const fetchMock = vi.fn(async () => jsonResponse(referenceResponse))
    vi.stubGlobal('fetch', fetchMock)

    render(<App />)
    expect(screen.getByLabelText('Lienzo del grafo')).toBeTruthy()

    openTour()
    expect(screen.queryByLabelText('Lienzo del grafo')).toBeNull()
    expect(screen.getByRole('heading', { name: 'RouteLab — Tour' })).toBeTruthy()

    fillReferenceMatrix()
    fireEvent.click(screen.getByRole('button', { name: 'Comparar' }))

    const table = await screen.findByRole('table', { name: 'Comparación de estrategias' })
    expect(within(table).getAllByRole('row')).toHaveLength(4)
    expect(within(table).getByText('Fuerza bruta')).toBeTruthy()
    expect(within(table).getByText('Nearest Neighbor')).toBeTruthy()
    expect(within(table).getByText('Nearest Neighbor + 2-opt')).toBeTruthy()

    // Cada estrategia resuelta tiene su panel de tramos y todos suman el total (CA-8).
    expect(screen.getAllByRole('table', { name: /Detalle de tramos de/ })).toHaveLength(3)
    expect(screen.getAllByText('Total: 80')).toHaveLength(3)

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
  })

  it('muestra el 400 explicable y oculta la comparación (CA-9)', async () => {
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

    render(<App />)
    openTour()
    prepareSingleDestination()
    fireEvent.click(screen.getByRole('button', { name: 'Comparar' }))

    const alert = await screen.findByRole('alert')
    expect(within(alert).getByText('NEGATIVE_DISTANCE')).toBeTruthy()
    expect(within(alert).getByText('La distancia A-B es -1; debe ser >= 0.')).toBeTruthy()
    expect(within(alert).getByText('distance')).toBeTruthy()
    expect(within(alert).getByText('-1')).toBeTruthy()
    expect(screen.queryByRole('table', { name: 'Comparación de estrategias' })).toBeNull()
    expect(screen.queryByRole('table', { name: /Detalle de tramos de/ })).toBeNull()
  })

  it('un error de red muestra un mensaje de conexión', async () => {
    vi.stubGlobal(
      'fetch',
      vi.fn(async () => {
        throw new Error('Failed to fetch')
      }),
    )

    render(<App />)
    openTour()
    prepareSingleDestination()
    fireEvent.click(screen.getByRole('button', { name: 'Comparar' }))

    const alert = await screen.findByRole('alert')
    expect(within(alert).getByText('No se pudo conectar con la API.')).toBeTruthy()
  })

  it('editar la instancia limpia los resultados', async () => {
    vi.stubGlobal('fetch', vi.fn(async () => jsonResponse(referenceResponse)))

    render(<App />)
    openTour()
    prepareSingleDestination()
    fireEvent.click(screen.getByRole('button', { name: 'Comparar' }))
    await screen.findByRole('table', { name: 'Comparación de estrategias' })

    fireEvent.change(screen.getByLabelText('Distancia A-B'), { target: { value: '12' } })

    await waitFor(() =>
      expect(screen.queryByRole('table', { name: 'Comparación de estrategias' })).toBeNull(),
    )
  })

  it('editar la instancia limpia el error', async () => {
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

    render(<App />)
    openTour()
    prepareSingleDestination()
    fireEvent.click(screen.getByRole('button', { name: 'Comparar' }))
    await screen.findByRole('alert')

    fireEvent.change(screen.getByLabelText('Distancia A-B'), { target: { value: '12' } })

    await waitFor(() => expect(screen.queryByRole('alert')).toBeNull())
  })
})
