import { cleanup, fireEvent, render, screen, within } from '@testing-library/react'
import { afterEach, describe, expect, it, vi } from 'vitest'
import { TourEditor } from './TourEditor'
import type { TourDraft } from './TourEditor'

afterEach(cleanup)

function renderEditor() {
  const onChange = vi.fn()
  const onCompare = vi.fn()
  render(<TourEditor onChange={onChange} onCompare={onCompare} />)
  return { onChange, onCompare }
}

function lastDraft(onChange: ReturnType<typeof vi.fn>): TourDraft {
  return onChange.mock.calls.at(-1)?.[0] as TourDraft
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

function fillReferenceMatrix() {
  setDistance('A', 'B', '10')
  setDistance('A', 'C', '15')
  setDistance('A', 'D', '20')
  setDistance('B', 'C', '35')
  setDistance('B', 'D', '25')
  setDistance('C', 'D', '30')
}

function isCompareDisabled() {
  return screen.getByRole('button', { name: 'Comparar' }).hasAttribute('disabled')
}

describe('TourEditor (RF-1, RF-6, CA-5)', () => {
  it('construye una matriz simétrica desde el triángulo superior', () => {
    const { onChange } = renderEditor()
    setDepot('A')
    addDestination()
    addDestination()
    addDestination()

    // Nombres automáticos: B, C, D. La mitad inferior no es editable.
    expect(screen.getByLabelText('Distancia A-B')).toBeTruthy()
    expect(screen.getByLabelText('Distancia B-C')).toBeTruthy()
    expect(screen.queryByLabelText('Distancia B-A')).toBeNull()
    expect(screen.queryByLabelText('Distancia C-A')).toBeNull()

    fillReferenceMatrix()

    expect(lastDraft(onChange)).toEqual({
      depot: 'A',
      destinations: ['B', 'C', 'D'],
      distances: [
        [0, 10, 15, 20],
        [10, 0, 35, 25],
        [15, 35, 0, 30],
        [20, 25, 30, 0],
      ],
    })
  })

  it('refleja la mitad inferior con el mismo valor que el triángulo superior', () => {
    renderEditor()
    setDepot('A')
    addDestination()
    addDestination()

    setDistance('A', 'B', '10')
    setDistance('B', 'C', '35')

    const table = screen.getByRole('table', { name: 'Matriz de distancias' })
    const rows = within(table).getAllByRole('row')

    // Fila 0 = cabecera; fila 1 = A, fila 2 = B, fila 3 = C.
    const rowB = within(rows[2]).getAllByRole('cell')
    expect(rowB[0].textContent).toBe('10')

    const rowC = within(rows[3]).getAllByRole('cell')
    expect(rowC[1].textContent).toBe('35')
  })

  it('añade y quita destinos manteniendo la matriz cuadrada', () => {
    const { onChange } = renderEditor()
    setDepot('A')
    addDestination()
    addDestination()
    addDestination()
    fillReferenceMatrix()

    fireEvent.click(screen.getByRole('button', { name: 'Quitar destino B' }))

    expect(screen.queryByLabelText('Distancia A-B')).toBeNull()
    expect(screen.getByLabelText('Distancia C-D')).toBeTruthy()
    expect(lastDraft(onChange)).toEqual({
      depot: 'A',
      destinations: ['C', 'D'],
      distances: [
        [0, 15, 20],
        [15, 0, 30],
        [20, 30, 0],
      ],
    })
  })

  it('avisa al llegar al 11.º destino sin bloquear la comparación', () => {
    const { onChange } = renderEditor()
    setDepot('A')
    for (let index = 0; index < 10; index++) {
      addDestination()
    }

    expect(screen.queryByText(/La fuerza bruta solo admite 10 destinos/)).toBeNull()

    addDestination()

    const warning = screen.getByText(/La fuerza bruta solo admite 10 destinos/)
    expect(warning.textContent).toContain('11')
    expect(warning.closest('[role="status"]')).not.toBeNull()
    expect(screen.queryByRole('alert')).toBeNull()
    expect(lastDraft(onChange).destinations).toHaveLength(11)
  })

  it('valida depósito, nombres y distancias antes de permitir comparar', () => {
    renderEditor()

    // Instancia vacía: se indica qué falta y no se puede comparar.
    expect(screen.getByText('Falta el depósito para comparar.')).toBeTruthy()
    expect(isCompareDisabled()).toBe(true)

    setDepot('A')

    // Solo el depósito es válido: [A] con distancia 0 (CA-10).
    expect(isCompareDisabled()).toBe(false)
    expect(screen.getByText(/Sin destinos: se comparará/)).toBeTruthy()

    addDestination()
    expect(screen.getByText('Falta la distancia A-B.')).toBeTruthy()
    expect(isCompareDisabled()).toBe(true)

    setDistance('A', 'B', '-1')
    expect(screen.getByText('La distancia A-B debe ser ≥ 0.')).toBeTruthy()
    expect(isCompareDisabled()).toBe(true)

    setDistance('A', 'B', '10')
    expect(isCompareDisabled()).toBe(false)

    fireEvent.change(screen.getByLabelText('Destino 1'), { target: { value: 'A' } })
    expect(screen.getByText(/Los nombres deben ser únicos/)).toBeTruthy()
    expect(isCompareDisabled()).toBe(true)
  })

  it('entrega la instancia completa al comparar', () => {
    const { onCompare } = renderEditor()
    setDepot('A')
    addDestination()
    setDistance('A', 'B', '10')

    fireEvent.click(screen.getByRole('button', { name: 'Comparar' }))

    expect(onCompare).toHaveBeenCalledTimes(1)
    expect(onCompare).toHaveBeenCalledWith({
      depot: 'A',
      destinations: ['B'],
      distances: [
        [0, 10],
        [10, 0],
      ],
    })
  })
})
