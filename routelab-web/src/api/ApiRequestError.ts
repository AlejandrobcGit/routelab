export type ApiErrorDetails = Record<string, unknown>

/** Error de la API con la información necesaria para explicar el rechazo (contrato §400). */
export class ApiRequestError extends Error {
  readonly code: string
  readonly details: ApiErrorDetails

  constructor(code: string, message: string, details: ApiErrorDetails) {
    super(message)
    this.name = 'ApiRequestError'
    this.code = code
    this.details = details
  }
}
