import type { TourResult, TourStrategy } from './types'
import './ComparisonTable.css'

const STRATEGY_LABELS: Record<TourStrategy, string> = {
  BRUTE_FORCE: 'Fuerza bruta',
  NEAREST_NEIGHBOR: 'Nearest Neighbor',
  NEAREST_NEIGHBOR_TWO_OPT: 'Nearest Neighbor + 2-opt',
}

type Props = {
  results: TourResult[]
}

/**
 * Comparador (RF-4, CA-6): una fila por estrategia con ruta, distancia y tiempo. La fila
 * `REJECTED` explica el rechazo con su motivo y nunca inventa una ruta.
 */
export function ComparisonTable({ results }: Props) {
  if (results.length === 0) {
    return null
  }

  return (
    <section className="comparison-table">
      <h2>Comparación de estrategias</h2>
      <table aria-label="Comparación de estrategias">
        <thead>
          <tr>
            <th scope="col">Estrategia</th>
            <th scope="col">Estado</th>
            <th scope="col">Ruta</th>
            <th scope="col">Distancia</th>
            <th scope="col">Tiempo</th>
          </tr>
        </thead>
        <tbody>
          {results.map((result) => (
            <tr key={result.strategy}>
              <th scope="row">{STRATEGY_LABELS[result.strategy]}</th>
              <td>{result.status === 'SOLVED' ? 'Resuelta' : 'Rechazada'}</td>
              {result.status === 'SOLVED' ? (
                <>
                  <td>{result.tour.join(' → ')}</td>
                  <td>{result.totalDistance}</td>
                  <td>{result.elapsedMillis} ms</td>
                </>
              ) : (
                <>
                  <td>{result.reason}</td>
                  <td>—</td>
                  <td>—</td>
                </>
              )}
            </tr>
          ))}
        </tbody>
      </table>
    </section>
  )
}
