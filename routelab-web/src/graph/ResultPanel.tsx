import { ApiRequestError } from './api'
import type { ShortestPathResponse } from './api'
import './ResultPanel.css'

type Props = {
  result: ShortestPathResponse | null
  error: Error | null
  pending: boolean
}

/**
 * Panel de resultado (US-3, US-4, CA-8). "Sin camino" es un resultado válido y se explica con
 * su `reason`; un 400 se explica con código, mensaje y `details` (skill `explainable-results`).
 */
export function ResultPanel({ result, error, pending }: Props) {
  if (pending) {
    return (
      <section className="result-panel" aria-label="Resultado">
        <p role="status">Calculando…</p>
      </section>
    )
  }

  if (error instanceof ApiRequestError) {
    return (
      <section className="result-panel result-panel--error" aria-label="Resultado" role="alert">
        <p>
          {error.code}: {error.message}
        </p>
        <ul>
          {Object.entries(error.details).map(([key, value]) => (
            <li key={key}>
              {key}: {String(value)}
            </li>
          ))}
        </ul>
      </section>
    )
  }

  if (error !== null) {
    return (
      <section className="result-panel result-panel--error" aria-label="Resultado" role="alert">
        <p>No se pudo conectar con la API.</p>
      </section>
    )
  }

  if (result?.status === 'SOLVED') {
    return (
      <section className="result-panel" aria-label="Resultado">
        <p>Coste: {result.totalCost}</p>
        <p>Ruta: {result.path.join(' → ')}</p>
      </section>
    )
  }

  if (result?.status === 'NO_PATH') {
    return (
      <section className="result-panel" aria-label="Resultado">
        <p>{result.reason}</p>
      </section>
    )
  }

  return null
}
