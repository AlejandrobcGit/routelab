import { cleanup, fireEvent, render, screen } from '@testing-library/react'
import { afterEach, describe, expect, it } from 'vitest'
import { GraphEditor } from './GraphEditor'

afterEach(cleanup)

/** Coloca un nodo con clic en el lienzo, como describe plan.md §5 (sin arrastrar). */
function addNode(name: string, x: number, y: number) {
  fireEvent.change(screen.getByLabelText('Nombre del nodo'), { target: { value: name } })
  fireEvent.click(screen.getByLabelText('Lienzo del grafo'), { clientX: x, clientY: y })
}

function clickNode(name: string) {
  fireEvent.click(screen.getByRole('button', { name: `Nodo ${name}` }))
}

function setWeight(weight: string) {
  fireEvent.change(screen.getByLabelText('Peso de la nueva arista'), { target: { value: weight } })
}

function summary() {
  return screen.getByRole('status').textContent
}

function isHighlighted(label: string) {
  return screen.getByLabelText(label).getAttribute('data-highlighted') === 'true'
}

describe('GraphEditor (US-1, RF-6)', () => {
  it('creates a node where the canvas is clicked', () => {
    render(<GraphEditor />)

    addNode('A', 40, 50)

    // El nombre y las coordenadas del clic son los que aparecen en el SVG.
    const node = screen.getByRole('button', { name: 'Nodo A' })
    expect(node.getAttribute('cx')).toBe('40')
    expect(node.getAttribute('cy')).toBe('50')
    expect(summary()).toBe('Nodos: 1 · Aristas: 0')
    expect(screen.queryByRole('alert')).toBeNull()
  })

  it('rejects blank and duplicate names with an explainable message', () => {
    render(<GraphEditor />)

    fireEvent.click(screen.getByLabelText('Lienzo del grafo'), { clientX: 10, clientY: 10 })
    expect(screen.getByRole('alert').textContent).toContain('Escribe un nombre')
    expect(summary()).toBe('Nodos: 0 · Aristas: 0')

    addNode('A', 20, 20)
    addNode('   ', 30, 30)
    expect(screen.getByRole('alert').textContent).toContain('Escribe un nombre')

    addNode('A', 40, 40)
    expect(screen.getByRole('alert').textContent).toContain("Ya existe un nodo con el nombre 'A'")
    // Ninguno de los rechazos añadió un nodo.
    expect(summary()).toBe('Nodos: 1 · Aristas: 0')
  })

  it('creates an undirected edge with the entered weight from two node clicks', () => {
    render(<GraphEditor />)
    addNode('A', 20, 20)
    addNode('B', 80, 20)
    setWeight('2.5')

    clickNode('A')
    expect(screen.getByRole('alert').textContent).toContain('Origen A')
    clickNode('B')

    // RF-3: A-B es la misma arista que B-A; se muestra una sola vez con su peso.
    expect(summary()).toBe('Nodos: 2 · Aristas: 1')
    expect(screen.getByText('A — B (2.5)')).toBeTruthy()
  })

  it('rejects negative weights, self loops and duplicate edges', () => {
    render(<GraphEditor />)
    addNode('A', 20, 20)
    addNode('B', 80, 20)

    setWeight('-1')
    clickNode('A')
    clickNode('B')
    expect(screen.getByRole('alert').textContent).toContain('peso debe ser')
    expect(summary()).toBe('Nodos: 2 · Aristas: 0')

    setWeight('2')
    clickNode('A')
    clickNode('B')
    expect(summary()).toBe('Nodos: 2 · Aristas: 1')

    clickNode('B')
    clickNode('A')
    expect(screen.getByRole('alert').textContent).toContain('Ya existe una arista entre A y B')
    expect(summary()).toBe('Nodos: 2 · Aristas: 1')

    clickNode('A')
    clickNode('A')
    expect(screen.getByRole('alert').textContent).toContain('no puede unir un nodo consigo mismo')
    expect(summary()).toBe('Nodos: 2 · Aristas: 1')
  })

  it('edits a weight and deletes edges and nodes with their incident edges', () => {
    render(<GraphEditor />)
    addNode('A', 20, 20)
    addNode('B', 80, 20)
    addNode('C', 140, 20)
    setWeight('2')
    clickNode('A')
    clickNode('B')
    setWeight('3')
    clickNode('B')
    clickNode('C')

    fireEvent.change(screen.getByLabelText('Peso de A-B'), { target: { value: '4.5' } })
    expect(screen.getByText('A — B (4.5)')).toBeTruthy()

    fireEvent.click(screen.getByRole('button', { name: 'Eliminar arista A-B' }))
    expect(summary()).toBe('Nodos: 3 · Aristas: 1')

    // Al eliminar B desaparece también B-C, porque no puede quedar una arista huérfana.
    fireEvent.click(screen.getByRole('button', { name: 'Eliminar nodo B' }))
    expect(summary()).toBe('Nodos: 2 · Aristas: 0')
    expect(screen.queryByText('B — C (3)')).toBeNull()
  })
})

describe('GraphEditor: resaltado en aislamiento (RF-7, CA-8)', () => {
  it('resalta nodos y aristas del camino aunque vaya en sentido inverso (RF-3)', () => {
    const { rerender } = render(<GraphEditor />)
    addNode('A', 20, 20)
    addNode('B', 80, 20)
    addNode('C', 140, 20)
    addNode('D', 200, 20)
    setWeight('2')
    clickNode('A')
    clickNode('B')
    setWeight('3')
    clickNode('B')
    clickNode('C')

    // Las aristas se crearon A-B y B-C; el camino vuelve C→B→A.
    rerender(<GraphEditor highlightPath={['C', 'B', 'A']} />)

    expect(isHighlighted('Nodo A')).toBe(true)
    expect(isHighlighted('Nodo B')).toBe(true)
    expect(isHighlighted('Nodo C')).toBe(true)
    expect(isHighlighted('Nodo D')).toBe(false)
    expect(isHighlighted('Arista A-B')).toBe(true)
    expect(isHighlighted('Arista B-C')).toBe(true)
  })

  it('un camino de un solo nodo resalta solo ese nodo (CA-2)', () => {
    const { rerender } = render(<GraphEditor />)
    addNode('A', 20, 20)
    addNode('B', 80, 20)
    setWeight('1')
    clickNode('A')
    clickNode('B')

    rerender(<GraphEditor highlightPath={['A']} />)

    expect(isHighlighted('Nodo A')).toBe(true)
    expect(isHighlighted('Nodo B')).toBe(false)
    expect(isHighlighted('Arista A-B')).toBe(false)
  })

  it('no resalta nada sin highlightPath y reacciona a cambios de la prop', () => {
    const { rerender } = render(<GraphEditor />)
    addNode('A', 20, 20)
    addNode('B', 80, 20)
    setWeight('1')
    clickNode('A')
    clickNode('B')

    expect(isHighlighted('Nodo A')).toBe(false)
    expect(isHighlighted('Arista A-B')).toBe(false)

    rerender(<GraphEditor highlightPath={['A', 'B']} />)
    expect(isHighlighted('Nodo A')).toBe(true)
    expect(isHighlighted('Arista A-B')).toBe(true)

    rerender(<GraphEditor highlightPath={[]} />)
    expect(isHighlighted('Nodo A')).toBe(false)
    expect(isHighlighted('Arista A-B')).toBe(false)
  })
})
