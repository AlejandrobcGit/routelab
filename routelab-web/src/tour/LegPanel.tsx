import type { TourResult } from './types'
import { STRATEGY_LABELS } from './strategyLabels'
import './LegPanel.css'

type Props = {
  result: TourResult
}

/**
 * Explicabilidad (RF-5, CA-8): tramos en orden con su distancia y la suma, que coincide con el
 * total de la estrategia. Un rechazo se explica con su motivo y no inventa tramos.
 */
export function LegPanel({ result }: Props) {
  const strategy = STRATEGY_LABELS[result.strategy]

  if (result.status === 'REJECTED') {
    return (
      <section className="leg-panel leg-panel--rejected" aria-label={`Tramos de ${strategy}`}>
        <h2>{strategy}</h2>
        <p role="status">{result.reason}</p>
      </section>
    )
  }

  const total = result.legs.reduce((sum, leg) => sum + leg.distance, 0)

  return (
    <section className="leg-panel" aria-label={`Tramos de ${strategy}`}>
      <h2>{strategy}</h2>
      {result.legs.length === 0 ? (
        <p className="leg-panel__empty">Sin tramos: la ruta solo contiene el depósito.</p>
      ) : (
        <table aria-label={`Detalle de tramos de ${strategy}`}>
          <thead>
            <tr>
              <th scope="col">#</th>
              <th scope="col">Tramo</th>
              <th scope="col">Distancia</th>
            </tr>
          </thead>
          <tbody>
            {result.legs.map((leg, index) => (
              <tr key={`${index}-${leg.from}-${leg.to}`}>
                <td>{index + 1}</td>
                <td>
                  {leg.from} → {leg.to}
                </td>
                <td>{leg.distance}</td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
      <p className="leg-panel__total">Total: {total}</p>
    </section>
  )
}
