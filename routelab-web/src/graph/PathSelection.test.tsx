import { cleanup, fireEvent, render, screen } from '@testing-library/react'
import { afterEach, describe, expect, it, vi } from 'vitest'
import { PathSelection } from './PathSelection'

afterEach(cleanup)

describe('PathSelection (US-2)', () => {
  it('only offers existing nodes and reports both endpoints', () => {
    const onOriginChange = vi.fn()
    const onDestinationChange = vi.fn()
    render(
      <PathSelection
        nodes={['A', 'B', 'C']}
        origin=""
        destination=""
        onOriginChange={onOriginChange}
        onDestinationChange={onDestinationChange}
        onCalculate={vi.fn()}
      />,
    )

    // El mismo nodo se ofrece como origen y como destino.
    expect(screen.getAllByRole('option', { name: 'A' })).toHaveLength(2)
    expect(screen.queryAllByRole('option', { name: 'Z' })).toHaveLength(0)
    expect(screen.getByRole('button', { name: 'Calcular' }).hasAttribute('disabled')).toBe(true)

    fireEvent.change(screen.getByLabelText('Origen'), { target: { value: 'A' } })
    fireEvent.change(screen.getByLabelText('Destino'), { target: { value: 'B' } })

    expect(onOriginChange).toHaveBeenCalledWith('A')
    expect(onDestinationChange).toHaveBeenCalledWith('B')
  })

  it('allows calculating only when origin and destination are chosen', () => {
    const onCalculate = vi.fn()
    render(
      <PathSelection
        nodes={['A', 'B']}
        origin="A"
        destination="B"
        onOriginChange={vi.fn()}
        onDestinationChange={vi.fn()}
        onCalculate={onCalculate}
      />,
    )

    const button = screen.getByRole('button', { name: 'Calcular' })
    expect(button.hasAttribute('disabled')).toBe(false)
    fireEvent.click(button)
    expect(onCalculate).toHaveBeenCalledTimes(1)
  })
})
