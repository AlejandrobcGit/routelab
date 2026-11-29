import { cleanup, fireEvent, render, screen } from '@testing-library/react'
import { afterEach, describe, expect, it, vi } from 'vitest'
import App from './App'

afterEach(() => {
  cleanup()
  vi.unstubAllGlobals()
})

function addNode(name: string, x: number, y: number) {
  fireEvent.change(screen.getByLabelText('Nombre del nodo'), { target: { value: name } })
  fireEvent.click(screen.getByLabelText('Lienzo del grafo'), { clientX: x, clientY: y })
}

function connect(from: string, to: string, weight: number) {
  fireEvent.change(screen.getByLabelText('Peso de la nueva arista'), {
    target: { value: String(weight) },
  })
  fireEvent.click(screen.getByRole('button', { name: `Nodo ${from}` }))
  fireEvent.click(screen.getByRole('button', { name: `Nodo ${to}` }))
}

function choose(origin: string, destination: string) {
  fireEvent.change(screen.getByLabelText('Origen'), { target: { value: origin } })
  fireEvent.change(screen.getByLabelText('Destino'), { target: { value: destination } })
}

describe('flujo US-2 en la interfaz', () => {
  it('calcula A→D del grafo de referencia y muestra ruta y coste', async () => {
    const fetchMock = vi.fn(
      async (_input: RequestInfo | URL, _init?: RequestInit) =>
        new Response(
          JSON.stringify({ status: 'SOLVED', path: ['A', 'C', 'D'], totalCost: 5 }),
          { status: 200, headers: { 'Content-Type': 'application/json' } },
        ),
    )
    vi.stubGlobal('fetch', fetchMock)
    render(<App />)

    addNode('A', 10, 10)
    addNode('B', 100, 10)
    addNode('C', 10, 100)
    addNode('D', 100, 100)
    connect('A', 'B', 4)
    connect('B', 'D', 7)
    connect('A', 'C', 2)
    connect('C', 'D', 3)
    choose('A', 'D')
    fireEvent.click(screen.getByRole('button', { name: 'Calcular' }))

    // CA-1: el backend resuelve A-C-D con coste 5 a partir del grafo dibujado.
    expect(await screen.findByText('Coste: 5 · A → C → D')).toBeTruthy()
    const [, init] = fetchMock.mock.calls[0]
    expect(JSON.parse(String(init?.body))).toEqual({
      nodes: ['A', 'B', 'C', 'D'],
      edges: [
        { from: 'A', to: 'B', weight: 4 },
        { from: 'B', to: 'D', weight: 7 },
        { from: 'A', to: 'C', weight: 2 },
        { from: 'C', to: 'D', weight: 3 },
      ],
      origin: 'A',
      destination: 'D',
    })
  })

  it('muestra el mensaje explicable devuelto por un 400', async () => {
    vi.stubGlobal(
      'fetch',
      vi.fn(
        async () =>
          new Response(
            JSON.stringify({
              error: 'NEGATIVE_WEIGHT',
              message: 'La arista A-B tiene peso -1. Los pesos deben ser >= 0.',
              details: { from: 'A', to: 'B', weight: -1 },
            }),
            { status: 400, headers: { 'Content-Type': 'application/json' } },
          ),
      ),
    )
    render(<App />)

    addNode('A', 10, 10)
    addNode('B', 100, 10)
    connect('A', 'B', 1)
    choose('A', 'B')
    fireEvent.click(screen.getByRole('button', { name: 'Calcular' }))

    const alert = await screen.findByRole('alert')
    expect(alert.textContent).toContain('NEGATIVE_WEIGHT')
    expect(alert.textContent).toContain('La arista A-B tiene peso -1')
  })
})
