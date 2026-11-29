import { cleanup, render, screen } from '@testing-library/react'
import { afterEach, describe, expect, it } from 'vitest'
import { ApiRequestError } from './api'
import { ResultPanel } from './ResultPanel'

afterEach(cleanup)

describe('ResultPanel (US-3, US-4, CA-8)', () => {
  it('muestra el coste y la ruta de un SOLVED', () => {
    render(
      <ResultPanel
        result={{ status: 'SOLVED', path: ['A', 'C', 'D'], totalCost: 5 }}
        error={null}
        pending={false}
      />,
    )

    expect(screen.getByText('Coste: 5')).toBeTruthy()
    expect(screen.getByText('Ruta: A → C → D')).toBeTruthy()
  })

  it('explica por qué no hay camino', () => {
    render(
      <ResultPanel
        result={{
          status: 'NO_PATH',
          path: [],
          totalCost: 0,
          reason: 'No existe camino entre A y E: pertenecen a componentes desconectadas.',
        }}
        error={null}
        pending={false}
      />,
    )

    expect(screen.getByText(/No existe camino entre A y E/)).toBeTruthy()
    expect(screen.queryByText(/Coste:/)).toBeNull()
  })

  it('muestra código, mensaje y details de un error 400', () => {
    render(
      <ResultPanel
        result={null}
        error={
          new ApiRequestError('NEGATIVE_WEIGHT', 'La arista A-B tiene peso -1.', {
            from: 'A',
            to: 'B',
            weight: -1,
          })
        }
        pending={false}
      />,
    )

    const alert = screen.getByRole('alert')
    expect(alert.textContent).toContain('NEGATIVE_WEIGHT')
    expect(alert.textContent).toContain('La arista A-B tiene peso -1.')
    expect(screen.getByText('from: A')).toBeTruthy()
    expect(screen.getByText('to: B')).toBeTruthy()
    expect(screen.getByText('weight: -1')).toBeTruthy()
  })

  it('indica que el cálculo está en curso', () => {
    render(<ResultPanel result={null} error={null} pending />)
    expect(screen.getByRole('status').textContent).toContain('Calculando')
  })

  it('explica un fallo de red sin inventar un código de API', () => {
    render(<ResultPanel result={null} error={new Error('fetch failed')} pending={false} />)

    expect(screen.getByRole('alert').textContent).toContain('No se pudo conectar con la API.')
    expect(screen.queryByText(/Coste:/)).toBeNull()
  })

  it('da prioridad a pending sobre un resultado o error obsoleto', () => {
    render(
      <ResultPanel
        result={{ status: 'SOLVED', path: ['A'], totalCost: 0 }}
        error={new ApiRequestError('INVALID_REQUEST', 'obsoleto', {})}
        pending
      />,
    )

    expect(screen.getByRole('status').textContent).toContain('Calculando')
    expect(screen.queryByText(/Coste:/)).toBeNull()
    expect(screen.queryByRole('alert')).toBeNull()
  })

  it('muestra origen = destino como ruta de un nodo y coste 0 (CA-2)', () => {
    render(
      <ResultPanel
        result={{ status: 'SOLVED', path: ['A'], totalCost: 0 }}
        error={null}
        pending={false}
      />,
    )

    expect(screen.getByText('Coste: 0')).toBeTruthy()
    expect(screen.getByText('Ruta: A')).toBeTruthy()
  })

  it('conserva los decimales del coste (RF-4)', () => {
    render(
      <ResultPanel
        result={{ status: 'SOLVED', path: ['A', 'B'], totalCost: 2.5 }}
        error={null}
        pending={false}
      />,
    )

    expect(screen.getByText('Coste: 2.5')).toBeTruthy()
    expect(screen.getByText('Ruta: A → B')).toBeTruthy()
  })

  it('no dibuja detalles vacíos en un error 400', () => {
    render(
      <ResultPanel
        result={null}
        error={new ApiRequestError('INVALID_REQUEST', 'Falta el JSON.', {})}
        pending={false}
      />,
    )

    const alert = screen.getByRole('alert')
    expect(alert.textContent).toContain('INVALID_REQUEST: Falta el JSON.')
    expect(screen.queryAllByRole('listitem')).toHaveLength(0)
  })
})
