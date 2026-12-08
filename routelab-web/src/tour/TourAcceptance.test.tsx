import { cleanup, fireEvent, render, screen, waitFor, within } from '@testing-library/react'
import { afterEach, describe, expect, it, vi } from 'vitest'
import App from '../App'
import type { TourLeg, TourResponse, TourResult, TourStrategy } from './types'

afterEach(() => {
  cleanup()
  vi.unstubAllGlobals()
})

type Matrix = Record<string, number>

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

function setDistance(from: string, to: string, value: string) {
  fireEvent.change(screen.getByLabelText(`Distancia ${from}-${to}`), {
    target: { value },
  })
}

function fillMatrix(values: [string, string, string][]) {
  for (const [from, to, value] of values) {
    setDistance(from, to, value)
  }
}

function lookup(matrix: Matrix) {
  return (from: string, to: string) => matrix[[from, to].sort().join('-')] ?? 0
}

function legsFrom(
  tour: string[],
  distance: (from: string, to: string) => number,
): TourLeg[] {
  return tour.slice(1).map((to, index) => {
    const from = tour[index]
    return { from, to, distance: distance(from, to) }
  })
}

function solvedResult(
  strategy: TourStrategy,
  tour: string[],
  totalDistance: number,
  distance: (from: string, to: string) => number,
): TourResult {
  return {
    strategy,
    status: 'SOLVED',
    tour,
    totalDistance,
    elapsedMillis: 0.1,
    legs: legsFrom(tour, distance),
  }
}

const REFERENCE_MATRIX: Matrix = {
  'A-B': 10,
  'A-C': 15,
  'A-D': 20,
  'B-C': 35,
  'B-D': 25,
  'C-D': 30,
}

const REFERENCE_VALUES: [string, string, string][] = [
  ['A', 'B', '10'],
  ['A', 'C', '15'],
  ['A', 'D', '20'],
  ['B', 'C', '35'],
  ['B', 'D', '25'],
  ['C', 'D', '30'],
]

const COMPARISON_MATRIX: Matrix = {
  'A-B': 6,
  'A-C': 2,
  'A-D': 1,
  'B-C': 9,
  'B-D': 7,
  'C-D': 5,
}

const COMPARISON_VALUES: [string, string, string][] = [
  ['A', 'B', '6'],
  ['A', 'C', '2'],
  ['A', 'D', '1'],
  ['B', 'C', '9'],
  ['B', 'D', '7'],
  ['C', 'D', '5'],
]

const EDITED_MATRIX: Matrix = { ...REFERENCE_MATRIX, 'C-D': 5 }

const ELEVEN_NAMES = ['A', 'B', 'C', 'D', 'E', 'F', 'G', 'H', 'I', 'J', 'K', 'L']
const ELEVEN_TOUR = [...ELEVEN_NAMES, 'A']

const referenceTour = ['A', 'B', 'D', 'C', 'A']

const referenceResponse: TourResponse = {
  depot: 'A',
  results: [
    solvedResult('BRUTE_FORCE', referenceTour, 80, lookup(REFERENCE_MATRIX)),
    solvedResult('NEAREST_NEIGHBOR', referenceTour, 80, lookup(REFERENCE_MATRIX)),
    solvedResult('NEAREST_NEIGHBOR_TWO_OPT', referenceTour, 80, lookup(REFERENCE_MATRIX)),
  ],
}

const comparisonResponse: TourResponse = {
  depot: 'A',
  results: [
    solvedResult('BRUTE_FORCE', ['A', 'C', 'B', 'D', 'A'], 19, lookup(COMPARISON_MATRIX)),
    solvedResult('NEAREST_NEIGHBOR', ['A', 'D', 'C', 'B', 'A'], 21, lookup(COMPARISON_MATRIX)),
    solvedResult(
      'NEAREST_NEIGHBOR_TWO_OPT',
      ['A', 'D', 'B', 'C', 'A'],
      19,
      lookup(COMPARISON_MATRIX),
    ),
  ],
}

const editedResponse: TourResponse = {
  depot: 'A',
  results: [
    solvedResult('BRUTE_FORCE', referenceTour, 55, lookup(EDITED_MATRIX)),
    solvedResult('NEAREST_NEIGHBOR', referenceTour, 55, lookup(EDITED_MATRIX)),
    solvedResult('NEAREST_NEIGHBOR_TWO_OPT', referenceTour, 55, lookup(EDITED_MATRIX)),
  ],
}

const elevenResponse: TourResponse = {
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
    solvedResult('NEAREST_NEIGHBOR', ELEVEN_TOUR, 12, () => 1),
    solvedResult('NEAREST_NEIGHBOR_TWO_OPT', ELEVEN_TOUR, 12, () => 1),
  ],
}

const depotOnlyResponse: TourResponse = {
  depot: 'A',
  results: [
    solvedResult('BRUTE_FORCE', ['A'], 0, () => 0),
    solvedResult('NEAREST_NEIGHBOR', ['A'], 0, () => 0),
    solvedResult('NEAREST_NEIGHBOR_TWO_OPT', ['A'], 0, () => 0),
  ],
}

function fillReferenceMatrix() {
  setDepot('A')
  addDestination()
  addDestination()
  addDestination()
  fillMatrix(REFERENCE_VALUES)
}

function fillComparisonMatrix() {
  setDepot('A')
  addDestination()
  addDestination()
  addDestination()
  fillMatrix(COMPARISON_VALUES)
}

function fillElevenUniformMatrix() {
  setDepot('A')
  for (let index = 0; index < 11; index++) {
    addDestination()
  }
  for (let from = 0; from < ELEVEN_NAMES.length; from++) {
    for (let to = from + 1; to < ELEVEN_NAMES.length; to++) {
      setDistance(ELEVEN_NAMES[from], ELEVEN_NAMES[to], '1')
    }
  }
}

function clickCompare() {
  fireEvent.click(screen.getByRole('button', { name: 'Comparar' }))
}

describe('verificación §9 de la spec 002 (T28)', () => {
  it('matriz de referencia: tres filas con 80/80/80 y tramos coherentes (CA-1, CA-2, CA-6, CA-8)', async () => {
    vi.stubGlobal('fetch', vi.fn(async () => jsonResponse(referenceResponse)))

    render(<App />)
    openTour()
    fillReferenceMatrix()
    clickCompare()

    const table = await screen.findByRole('table', { name: 'Comparación de estrategias' })
    expect(within(table).getAllByRole('row')).toHaveLength(4)
    expect(within(table).getAllByText('80')).toHaveLength(3)
    expect(within(table).getAllByText(referenceTour.join(' → '))).toHaveLength(3)
    expect(screen.getAllByRole('table', { name: /Detalle de tramos de/ })).toHaveLength(3)
    expect(screen.getAllByText('Total: 80')).toHaveLength(3)
  })

  it('matriz de comparación: NN 21 y 2-opt 19 (CA-3, CA-6)', async () => {
    vi.stubGlobal('fetch', vi.fn(async () => jsonResponse(comparisonResponse)))

    render(<App />)
    openTour()
    fillComparisonMatrix()
    clickCompare()

    const table = await screen.findByRole('table', { name: 'Comparación de estrategias' })
    expect(within(table).getAllByText('19')).toHaveLength(2)
    expect(within(table).getByText('21')).toBeTruthy()
    expect(within(table).getByText('A → D → C → B → A')).toBeTruthy()
    expect(within(table).getByText('A → D → B → C → A')).toBeTruthy()
    expect(screen.getAllByText('Total: 21')).toHaveLength(1)
    expect(screen.getAllByText('Total: 19')).toHaveLength(2)
  })

  it('11 destinos: la fuerza bruta se rechaza y las heurísticas responden (CA-5, CA-6)', async () => {
    vi.stubGlobal('fetch', vi.fn(async () => jsonResponse(elevenResponse)))

    render(<App />)
    openTour()
    fillElevenUniformMatrix()

    const warning = screen.getByText(/La fuerza bruta solo admite 10 destinos/)
    expect(warning.closest('[role="status"]')).not.toBeNull()
    const compare = screen.getByRole('button', { name: 'Comparar' })
    expect(compare.hasAttribute('disabled')).toBe(false)

    fireEvent.click(compare)

    const table = await screen.findByRole('table', { name: 'Comparación de estrategias' })
    expect(within(table).getAllByRole('row')).toHaveLength(4)
    expect(within(table).getByText('Rechazada')).toBeTruthy()
    expect(within(table).getByText(/admite como máximo 10 destinos/)).toBeTruthy()
    expect(within(table).getAllByText('Resuelta')).toHaveLength(2)
    expect(screen.getAllByText('Total: 12')).toHaveLength(2)
  }, 15_000)

  it('solo depósito: [A] con distancia 0 y mensaje sin destinos (CA-10)', async () => {
    vi.stubGlobal('fetch', vi.fn(async () => jsonResponse(depotOnlyResponse)))

    render(<App />)
    openTour()
    setDepot('A')
    expect(screen.getByText(/Sin destinos: se comparará \[A\] con distancia 0/)).toBeTruthy()

    clickCompare()

    const table = await screen.findByRole('table', { name: 'Comparación de estrategias' })
    expect(within(table).getAllByText('A')).toHaveLength(3)
    expect(within(table).getAllByText('0')).toHaveLength(3)
    expect(screen.getAllByText('Sin tramos: la ruta solo contiene el depósito.')).toHaveLength(3)
    expect(screen.getAllByText('Total: 0')).toHaveLength(3)
  })

  it('editar una distancia limpia y recalcula con el nuevo total (CA-6, CA-8)', async () => {
    const fetchMock = vi
      .fn()
      .mockResolvedValueOnce(jsonResponse(referenceResponse))
      .mockResolvedValueOnce(jsonResponse(editedResponse))
    vi.stubGlobal('fetch', fetchMock)

    render(<App />)
    openTour()
    fillReferenceMatrix()
    clickCompare()
    await screen.findByRole('table', { name: 'Comparación de estrategias' })
    expect(screen.getAllByText('Total: 80')).toHaveLength(3)

    setDistance('C', 'D', '5')
    await waitFor(() =>
      expect(
        screen.queryByRole('table', { name: 'Comparación de estrategias' }),
      ).toBeNull(),
    )

    clickCompare()

    const table = await screen.findByRole('table', { name: 'Comparación de estrategias' })
    expect(within(table).getAllByText('55')).toHaveLength(3)
    expect(screen.getAllByText('Total: 55')).toHaveLength(3)
    expect(fetchMock).toHaveBeenCalledTimes(2)
  })
})
