import { cleanup, render, screen, within } from '@testing-library/react'
import { afterEach, describe, expect, it } from 'vitest'
import { LegPanel } from './LegPanel'
import type { TourResult } from './types'

afterEach(cleanup)

const reference: TourResult = {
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
}

describe('LegPanel (RF-5, CA-8)', () => {
  it('muestra cada tramo con su distancia y la suma igual al total', () => {
    render(<LegPanel result={reference} />)

    const table = screen.getByRole('table', {
      name: 'Detalle de tramos de Fuerza bruta',
    })

    expect(within(table).getAllByRole('row')).toHaveLength(5)
    expect(within(table).getByText('A → B')).toBeTruthy()
    expect(within(table).getByText('B → D')).toBeTruthy()
    expect(within(table).getByText('D → C')).toBeTruthy()
    expect(within(table).getByText('C → A')).toBeTruthy()
    expect(within(table).getByText('10')).toBeTruthy()
    expect(within(table).getByText('25')).toBeTruthy()
    expect(within(table).getByText('30')).toBeTruthy()
    expect(within(table).getByText('15')).toBeTruthy()
    expect(screen.getByText('Total: 80')).toBeTruthy()

    const sum = reference.legs.reduce((total, leg) => total + leg.distance, 0)
    expect(sum).toBe(reference.totalDistance)
  })

  it('suma distancias decimales sin truncarlas', () => {
    const decimal: TourResult = {
      strategy: 'NEAREST_NEIGHBOR_TWO_OPT',
      status: 'SOLVED',
      tour: ['A', 'B', 'C', 'D', 'A'],
      totalDistance: 23.25,
      elapsedMillis: 0.05,
      legs: [
        { from: 'A', to: 'B', distance: 7.5 },
        { from: 'B', to: 'C', distance: 8.25 },
        { from: 'C', to: 'D', distance: 7.5 },
        { from: 'D', to: 'A', distance: 0 },
      ],
    }

    render(<LegPanel result={decimal} />)

    expect(screen.getByText('Total: 23.25')).toBeTruthy()
  })

  it('explica una estrategia rechazada sin inventar tramos', () => {
    const rejected: TourResult = {
      strategy: 'BRUTE_FORCE',
      status: 'REJECTED',
      tour: null,
      totalDistance: 0,
      elapsedMillis: 0,
      legs: [],
      reason: 'La fuerza bruta admite como máximo 10 destinos; la instancia tiene 11.',
      details: { destinations: 11, limit: 10 },
    }

    render(<LegPanel result={rejected} />)

    expect(screen.getByText(/admite como máximo 10 destinos/)).toBeTruthy()
    expect(screen.queryByRole('table')).toBeNull()
    expect(screen.queryByText(/Total:/)).toBeNull()
  })

  it('muestra total 0 cuando solo se visita el depósito', () => {
    const depotOnly: TourResult = {
      strategy: 'NEAREST_NEIGHBOR',
      status: 'SOLVED',
      tour: ['A'],
      totalDistance: 0,
      elapsedMillis: 0,
      legs: [],
    }

    render(<LegPanel result={depotOnly} />)

    expect(screen.getByText(/Sin tramos/)).toBeTruthy()
    expect(screen.getByText('Total: 0')).toBeTruthy()
  })
})
