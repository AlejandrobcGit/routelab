import { useEffect, useState } from 'react'
import type { MouseEvent } from 'react'
import type { GraphData, GraphEdge } from './types'
import './GraphEditor.css'

const NODE_RADIUS = 14

type Props = {
  onChange?: (graph: GraphData) => void
  /** Camino devuelto por la API; se resalta sobre el SVG (T15, RF-7). */
  highlightPath?: string[]
}

/** Clave no orientada: en esta fase A-B y B-A son la misma arista (RF-3). */
function edgeKey(from: string, to: string) {
  return [from, to].sort().join('\u0000')
}

function formatWeight(weight: number) {
  return String(weight)
}

/** Aristas del camino, comparadas sin orientación porque el grafo es no dirigido (RF-3). */
function highlightedEdgeKeys(path: string[]) {
  const keys = new Set<string>()
  for (let index = 0; index < path.length - 1; index++) {
    keys.add(edgeKey(path[index], path[index + 1]))
  }
  return keys
}

/**
 * Editor de grafos con SVG propio y layout por clic (plan.md §5). RF-6: crear y eliminar
 * nodos y aristas y editar pesos. Los rechazos se explican en pantalla, sin lanzar excepciones.
 */
export function GraphEditor({ onChange, highlightPath = [] }: Props) {
  const highlightedNodes = new Set(highlightPath)
  const highlightedEdges = highlightedEdgeKeys(highlightPath)
  const [nodes, setNodes] = useState<GraphData['nodes']>([])
  const [edges, setEdges] = useState<GraphEdge[]>([])
  const [nameDraft, setNameDraft] = useState('')
  const [weightDraft, setWeightDraft] = useState('1')
  const [origin, setOrigin] = useState<string | null>(null)
  const [error, setError] = useState<string | null>(null)

  useEffect(() => {
    onChange?.({ nodes, edges })
  }, [nodes, edges, onChange])

  function handleCanvasClick(event: MouseEvent<SVGSVGElement>) {
    const id = nameDraft.trim()
    if (id.length === 0) {
      setError('Escribe un nombre para el nodo antes de hacer clic en el lienzo.')
      return
    }
    if (nodes.some((node) => node.id === id)) {
      setError(`Ya existe un nodo con el nombre '${id}'.`)
      return
    }
    const rect = event.currentTarget.getBoundingClientRect()
    const x = Math.round(event.clientX - rect.left)
    const y = Math.round(event.clientY - rect.top)
    setNodes([...nodes, { id, x, y }])
    setNameDraft('')
    setError(null)
  }

  function handleNodeClick(id: string, event: MouseEvent<SVGCircleElement>) {
    // Sin esto, el clic sobre un nodo también llegaría al lienzo y crearía otro nodo.
    event.stopPropagation()
    if (origin === null) {
      setOrigin(id)
      setError(`Origen ${id} seleccionado: pulsa otro nodo.`)
      return
    }
    if (origin === id) {
      setOrigin(null)
      setError('Una arista no puede unir un nodo consigo mismo.')
      return
    }

    const weight = Number(weightDraft)
    if (weightDraft.trim().length === 0 || !Number.isFinite(weight) || weight < 0) {
      setOrigin(null)
      setError('El peso debe ser un número finito >= 0.')
      return
    }
    if (edges.some((edge) => edgeKey(edge.from, edge.to) === edgeKey(origin, id))) {
      setOrigin(null)
      const [first, second] = [origin, id].sort()
      setError(`Ya existe una arista entre ${first} y ${second}.`)
      return
    }

    setEdges([...edges, { from: origin, to: id, weight }])
    setOrigin(null)
    setError(null)
  }

  function handleWeightEdit(edge: GraphEdge, value: string) {
    const weight = Number(value)
    if (value.trim().length === 0 || !Number.isFinite(weight) || weight < 0) {
      setError('El peso debe ser un número finito >= 0.')
      return
    }
    setEdges(
      edges.map((item) =>
        edgeKey(item.from, item.to) === edgeKey(edge.from, edge.to)
          ? { ...item, weight }
          : item,
      ),
    )
    setError(null)
  }

  function deleteNode(id: string) {
    setNodes(nodes.filter((node) => node.id !== id))
    // No pueden quedar aristas huérfanas.
    setEdges(edges.filter((edge) => edge.from !== id && edge.to !== id))
    if (origin === id) {
      setOrigin(null)
    }
    setError(null)
  }

  function deleteEdge(edge: GraphEdge) {
    setEdges(edges.filter((item) => item !== edge))
    setError(null)
  }

  return (
    <section className="graph-editor" aria-label="Editor de grafo">
      <h2>Editor de grafo</h2>

      <div className="graph-editor__controls">
        <label htmlFor="node-name">Nombre del nodo</label>
        <input
          id="node-name"
          value={nameDraft}
          onChange={(event) => setNameDraft(event.target.value)}
        />
        <label htmlFor="edge-weight">Peso de la nueva arista</label>
        <input
          id="edge-weight"
          type="number"
          step="any"
          value={weightDraft}
          onChange={(event) => setWeightDraft(event.target.value)}
        />
        <p className="graph-editor__hint">
          Escribe el nombre y haz clic en el lienzo para colocar el nodo. Para conectar dos nodos,
          haz clic en cada uno.
        </p>
      </div>

      {error !== null && <p role="alert">{error}</p>}

      <svg
        className="graph-editor__canvas"
        aria-label="Lienzo del grafo"
        viewBox="0 0 600 360"
        onClick={handleCanvasClick}
      >
        {edges.map((edge) => {
          const from = nodes.find((node) => node.id === edge.from)
          const to = nodes.find((node) => node.id === edge.to)
          if (!from || !to) {
            return null
          }
          const key = edgeKey(edge.from, edge.to)
          const highlighted = highlightedEdges.has(key)
          return (
            <line
              key={key}
              x1={from.x}
              y1={from.y}
              x2={to.x}
              y2={to.y}
              aria-label={`Arista ${edge.from}-${edge.to}`}
              data-highlighted={highlighted ? 'true' : 'false'}
              className={`graph-editor__edge${highlighted ? ' graph-editor__edge--highlighted' : ''}`}
            />
          )
        })}
        {nodes.map((node) => {
          const highlighted = highlightedNodes.has(node.id)
          return (
            <g key={node.id}>
              <circle
                role="button"
                tabIndex={0}
                aria-label={`Nodo ${node.id}`}
                data-highlighted={highlighted ? 'true' : 'false'}
                className={`graph-editor__node${origin === node.id ? ' graph-editor__node--selected' : ''}${highlighted ? ' graph-editor__node--highlighted' : ''}`}
                cx={node.x}
                cy={node.y}
                r={NODE_RADIUS}
                onClick={(event) => handleNodeClick(node.id, event)}
              />
              <text x={node.x} y={node.y + 4} textAnchor="middle" pointerEvents="none">
                {node.id}
              </text>
            </g>
          )
        })}
      </svg>

      <p role="status">
        Nodos: {nodes.length} · Aristas: {edges.length}
      </p>

      <ul aria-label="Nodos" className="graph-editor__list">
        {nodes.map((node) => (
          <li key={node.id}>
            <span>{node.id}</span>
            <button type="button" onClick={() => deleteNode(node.id)}>
              Eliminar nodo {node.id}
            </button>
          </li>
        ))}
      </ul>

      <ul aria-label="Aristas" className="graph-editor__list">
        {edges.map((edge) => (
          <li key={edgeKey(edge.from, edge.to)}>
            <span>
              {edge.from} — {edge.to} ({formatWeight(edge.weight)})
            </span>
            <input
              type="number"
              step="any"
              aria-label={`Peso de ${edge.from}-${edge.to}`}
              defaultValue={edge.weight}
              onChange={(event) => handleWeightEdit(edge, event.target.value)}
            />
            <button type="button" onClick={() => deleteEdge(edge)}>
              Eliminar arista {edge.from}-{edge.to}
            </button>
          </li>
        ))}
      </ul>
    </section>
  )
}
