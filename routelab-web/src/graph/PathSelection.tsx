import './PathSelection.css'

type Props = {
  nodes: string[]
  origin: string
  destination: string
  onOriginChange: (value: string) => void
  onDestinationChange: (value: string) => void
  onCalculate: () => void
  disabled?: boolean
}

/** Selección de extremos (US-2). Solo ofrece nodos que existen en el grafo. */
export function PathSelection({
  nodes,
  origin,
  destination,
  onOriginChange,
  onDestinationChange,
  onCalculate,
  disabled = false,
}: Props) {
  const ready = !disabled && origin !== '' && destination !== ''

  return (
    <section className="path-selection" aria-label="Selección de extremos">
      <h2>Camino más corto</h2>
      <label htmlFor="origin">Origen</label>
      <select
        id="origin"
        value={origin}
        onChange={(event) => onOriginChange(event.target.value)}
      >
        <option value="">— selecciona —</option>
        {nodes.map((node) => (
          <option key={node} value={node}>
            {node}
          </option>
        ))}
      </select>

      <label htmlFor="destination">Destino</label>
      <select
        id="destination"
        value={destination}
        onChange={(event) => onDestinationChange(event.target.value)}
      >
        <option value="">— selecciona —</option>
        {nodes.map((node) => (
          <option key={node} value={node}>
            {node}
          </option>
        ))}
      </select>

      <button type="button" disabled={!ready} onClick={onCalculate}>
        Calcular
      </button>
    </section>
  )
}
