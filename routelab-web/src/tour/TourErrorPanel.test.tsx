import { cleanup, render, screen, within } from '@testing-library/react'
import { afterEach, describe, expect, it } from 'vitest'
import { ApiRequestError } from '../api/ApiRequestError'
import { TourErrorPanel } from './TourErrorPanel'

afterEach(cleanup)

describe('TourErrorPanel (CA-9)', () => {
  it('explica un 400 con código, mensaje y el par ofensor de details', () => {
    const error = new ApiRequestError(
      'NEGATIVE_DISTANCE',
      'La distancia A-B es -1; debe ser >= 0.',
      { from: 'A', to: 'B', distance: -1 },
    )

    render(<TourErrorPanel error={error} />)

    const alert = screen.getByRole('alert')
    expect(within(alert).getByText('Instancia rechazada')).toBeTruthy()
    expect(within(alert).getByText('NEGATIVE_DISTANCE')).toBeTruthy()
    expect(within(alert).getByText('La distancia A-B es -1; debe ser >= 0.')).toBeTruthy()
    expect(within(alert).getByText('from')).toBeTruthy()
    expect(within(alert).getByText('A')).toBeTruthy()
    expect(within(alert).getByText('to')).toBeTruthy()
    expect(within(alert).getByText('B')).toBeTruthy()
    expect(within(alert).getByText('distance')).toBeTruthy()
    expect(within(alert).getByText('-1')).toBeTruthy()
  })

  it('explica un error de red con un mensaje de conexión', () => {
    render(<TourErrorPanel error={new Error('Failed to fetch')} />)

    const alert = screen.getByRole('alert')
    expect(within(alert).getByText('No se pudo conectar con la API.')).toBeTruthy()
    expect(within(alert).queryByText(/NEGATIVE_DISTANCE/)).toBeNull()
  })

  it('no muestra nada si no hay error', () => {
    const { container } = render(<TourErrorPanel error={null} />)

    expect(container.firstChild).toBeNull()
    expect(screen.queryByRole('alert')).toBeNull()
  })
})
