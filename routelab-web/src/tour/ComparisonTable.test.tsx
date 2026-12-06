import { cleanup, render, screen, within } from '@testing-library/react'
import { afterEach, describe, expect, it } from 'vitest'
import { ComparisonTable } from './ComparisonTable'
import type { TourResult } from './types'

afterEach(cleanup)

const solvedReference: TourResult[] = [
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
]

describe('ComparisonTable (RF-4, CA-6)', () => {
  it('muestra una fila por estrategia con ruta, distancia y tiempo', () => {
    render(<ComparisonTable results={solvedReference} />)

    const table = screen.getByRole('table', { name: 'Comparación de estrategias' })

    expect(within(table).getAllByRole('row')).toHaveLength(4)
    expect(within(table).getByText('Fuerza bruta')).toBeTruthy()
    expect(within(table).getByText('Nearest Neighbor')).toBeTruthy()
    expect(within(table).getByText('Nearest Neighbor + 2-opt')).toBeTruthy()
    expect(within(table).getAllByText('A → B → D → C → A')).toHaveLength(3)
    expect(within(table).getAllByText('80')).toHaveLength(3)
    expect(within(table).getByText('0.4 ms')).toBeTruthy()
    expect(within(table).getByText('0.03 ms')).toBeTruthy()
    expect(within(table).getByText('0.05 ms')).toBeTruthy()
    expect(within(table).getAllByText('Resuelta')).toHaveLength(3)
  })

  it('explica la fila REJECTED con su motivo y sin ruta inventada', () => {
    const results: TourResult[] = [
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
      solvedReference[1],
      solvedReference[2],
    ]

    render(<ComparisonTable results={results} />)

    const table = screen.getByRole('table', { name: 'Comparación de estrategias' })
    const reason = screen.getByText(/La fuerza bruta admite como máximo 10 destinos/)
    const rejectedRow = reason.closest('tr')

    expect(within(table).getAllByRole('row')).toHaveLength(4)
    expect(rejectedRow).not.toBeNull()
    expect(within(rejectedRow as HTMLElement).getByText('Fuerza bruta')).toBeTruthy()
    expect(within(rejectedRow as HTMLElement).getByText('Rechazada')).toBeTruthy()
    expect(within(rejectedRow as HTMLElement).queryByText(/→/)).toBeNull()
    expect(within(rejectedRow as HTMLElement).getAllByText('—')).toHaveLength(2)
    expect(within(table).getAllByText('Resuelta')).toHaveLength(2)
  })

  it('no renderiza tabla si no hay resultados', () => {
    const { container } = render(<ComparisonTable results={[]} />)

    expect(container.querySelector('table')).toBeNull()
  })
})
