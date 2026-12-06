import { useState } from 'react'
import './TourEditor.css'

const BRUTE_FORCE_LIMIT = 10

/** Instancia tal como la consume la API: índice 0 = depósito y matriz cuadrada simétrica. */
export type TourDraft = {
  depot: string
  destinations: string[]
  distances: number[][]
}

type Props = {
  onChange?: (draft: TourDraft) => void
  onCompare?: (draft: TourDraft) => void
  pending?: boolean
}

type Validation = {
  valid: boolean
  message: string | null
}

function parseDistance(text: string) {
  const trimmed = text.trim()
  return trimmed === '' ? Number.NaN : Number(trimmed)
}

function toDraft(depot: string, destinations: string[], cells: string[][]): TourDraft {
  return {
    depot: depot.trim(),
    destinations: destinations.map((name) => name.trim()),
    distances: cells.map((row) => row.map(parseDistance)),
  }
}

/** Orden de validación del editor: depósito → nombres → distancias (RF-1). */
function validate(draft: TourDraft): Validation {
  if (draft.depot === '') {
    return { valid: false, message: 'Falta el depósito para comparar.' }
  }

  for (let index = 0; index < draft.destinations.length; index++) {
    if (draft.destinations[index] === '') {
      return { valid: false, message: `El destino ${index + 1} no tiene nombre.` }
    }
  }

  const names = [draft.depot, ...draft.destinations]
  const seen = new Set<string>()
  for (const name of names) {
    if (seen.has(name)) {
      return { valid: false, message: `Los nombres deben ser únicos: ${name} está repetido.` }
    }
    seen.add(name)
  }

  for (let from = 0; from < names.length; from++) {
    for (let to = from + 1; to < names.length; to++) {
      const distance = draft.distances[from][to]
      const pair = `${names[from]}-${names[to]}`
      if (Number.isNaN(distance)) {
        return { valid: false, message: `Falta la distancia ${pair}.` }
      }
      if (!Number.isFinite(distance)) {
        return { valid: false, message: `La distancia ${pair} no es un número finito.` }
      }
      if (distance < 0) {
        return { valid: false, message: `La distancia ${pair} debe ser ≥ 0.` }
      }
    }
  }

  return { valid: true, message: null }
}

/** Siguiente letra libre: agiliza crear B, C, D… sin teclear nombres (RF-6). */
function nextDestinationName(depot: string, destinations: string[]) {
  const used = new Set([depot.trim(), ...destinations.map((name) => name.trim())])
  for (let code = 65; code <= 90; code++) {
    const letter = String.fromCharCode(code)
    if (!used.has(letter)) {
      return letter
    }
  }
  return `Destino ${destinations.length + 1}`
}

export function TourEditor({ onChange, onCompare, pending = false }: Props) {
  const [depot, setDepot] = useState('')
  const [destinations, setDestinations] = useState<string[]>([])
  // Matriz (N+1)×(N+1) de texto; solo la mitad superior es editable y la inferior la refleja.
  const [cells, setCells] = useState<string[][]>([['0']])

  const draft = toDraft(depot, destinations, cells)
  const validation = validate(draft)
  const canCompare = validation.valid && !pending
  const names = [draft.depot, ...draft.destinations]
  const bruteForceWarning = destinations.length > BRUTE_FORCE_LIMIT

  function update(nextDepot: string, nextDestinations: string[], nextCells: string[][]) {
    setDepot(nextDepot)
    setDestinations(nextDestinations)
    setCells(nextCells)
    onChange?.(toDraft(nextDepot, nextDestinations, nextCells))
  }

  function changeDestination(index: number, value: string) {
    const nextDestinations = destinations.map((name, current) =>
      current === index ? value : name,
    )
    update(depot, nextDestinations, cells)
  }

  function addDestination() {
    const size = cells.length + 1
    const nextCells = cells.map((row) => [...row, ''])
    nextCells.push(Array.from({ length: size }, (_, column) => (column === size - 1 ? '0' : '')))
    update(depot, [...destinations, nextDestinationName(depot, destinations)], nextCells)
  }

  function removeDestination(index: number) {
    const nodeIndex = index + 1
    const nextCells = cells
      .filter((_, row) => row !== nodeIndex)
      .map((row) => row.filter((_, column) => column !== nodeIndex))
    update(
      depot,
      destinations.filter((_, current) => current !== index),
      nextCells,
    )
  }

  function changeDistance(from: number, to: number, value: string) {
    const nextCells = cells.map((row) => [...row])
    nextCells[from][to] = value
    nextCells[to][from] = value
    update(depot, destinations, nextCells)
  }

  function displayName(name: string, index: number) {
    if (name !== '') {
      return name
    }
    return index === 0 ? 'Depósito' : `Destino ${index}`
  }

  return (
    <section className="tour-editor" aria-label="Editor de la instancia del tour">
      <h2>Instancia</h2>

      <div className="tour-editor__depot">
        <label htmlFor="tour-depot">Depósito</label>
        <input
          id="tour-depot"
          type="text"
          value={depot}
          onChange={(event) => update(event.target.value, destinations, cells)}
        />
      </div>

      <fieldset className="tour-editor__destinations">
        <legend>Destinos</legend>
        {destinations.length === 0 ? (
          <p className="tour-editor__empty">Sin destinos todavía.</p>
        ) : (
          destinations.map((name, index) => (
            <div className="tour-editor__destination" key={index}>
              <label htmlFor={`tour-destination-${index}`}>Destino {index + 1}</label>
              <input
                id={`tour-destination-${index}`}
                type="text"
                value={name}
                onChange={(event) => changeDestination(index, event.target.value)}
              />
              <button
                type="button"
                aria-label={`Quitar destino ${name.trim() || index + 1}`}
                onClick={() => removeDestination(index)}
              >
                Quitar
              </button>
            </div>
          ))
        )}
      </fieldset>

      <button type="button" className="tour-editor__add" onClick={addDestination}>
        Añadir destino
      </button>

      <table className="tour-editor__matrix" aria-label="Matriz de distancias">
        <thead>
          <tr>
            <th scope="col">Desde \ hasta</th>
            {names.map((name, index) => (
              <th scope="col" key={index}>
                {displayName(name, index)}
              </th>
            ))}
          </tr>
        </thead>
        <tbody>
          {names.map((rowName, from) => (
            <tr key={from}>
              <th scope="row">{displayName(rowName, from)}</th>
              {names.map((columnName, to) => {
                if (to < from) {
                  return (
                    <td className="tour-editor__mirror" key={to}>
                      {cells[from][to]}
                    </td>
                  )
                }
                if (to === from) {
                  return (
                    <td className="tour-editor__diagonal" key={to}>
                      0
                    </td>
                  )
                }
                return (
                  <td key={to}>
                    <input
                      aria-label={`Distancia ${displayName(rowName, from)}-${displayName(columnName, to)}`}
                      inputMode="decimal"
                      value={cells[from][to]}
                      onChange={(event) => changeDistance(from, to, event.target.value)}
                    />
                  </td>
                )
              })}
            </tr>
          ))}
        </tbody>
      </table>

      {bruteForceWarning && (
        <p className="tour-editor__warning" role="status">
          La fuerza bruta solo admite {BRUTE_FORCE_LIMIT} destinos: con {destinations.length} se
          rechazará esa fila y las heurísticas seguirán respondiendo.
        </p>
      )}

      {validation.message !== null ? (
        <p className="tour-editor__validation" role="status">
          {validation.message}
        </p>
      ) : destinations.length === 0 ? (
        <p className="tour-editor__hint" role="status">
          Sin destinos: se comparará [{draft.depot}] con distancia 0.
        </p>
      ) : null}

      <button
        type="button"
        className="tour-editor__compare"
        disabled={!canCompare}
        onClick={() => onCompare?.(draft)}
      >
        {pending ? 'Comparando…' : 'Comparar'}
      </button>
    </section>
  )
}
