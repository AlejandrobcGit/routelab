import { ApiRequestError } from '../api/ApiRequestError'
import './TourErrorPanel.css'

type Props = {
  error: Error | null
}

/**
 * Rechazo explicable (CA-9): un 400 de la API muestra código, mensaje y `details` con el par
 * ofensor. La vista oculta la comparación mientras este panel está visible (T26).
 */
export function TourErrorPanel({ error }: Props) {
  if (error === null) {
    return null
  }

  if (!(error instanceof ApiRequestError)) {
    return (
      <section
        className="tour-error-panel tour-error-panel--network"
        role="alert"
        aria-label="Error de conexión"
      >
        <p>No se pudo conectar con la API.</p>
      </section>
    )
  }

  return (
    <section className="tour-error-panel" role="alert" aria-label="Instancia rechazada">
      <h2>Instancia rechazada</h2>
      <p className="tour-error-panel__code">
        <code>{error.code}</code>
      </p>
      <p className="tour-error-panel__message">{error.message}</p>
      {Object.keys(error.details).length > 0 && (
        <dl className="tour-error-panel__details">
          {Object.entries(error.details).map(([key, value]) => (
            <div key={key}>
              <dt>{key}</dt>
              <dd>{String(value)}</dd>
            </div>
          ))}
        </dl>
      )}
    </section>
  )
}
