import { ApiRequestError, type ApiErrorDetails } from '../api/ApiRequestError'
import type { TourRequest, TourResponse } from './types'

export const COMPARE_TOUR_PATH = '/api/tour/compare'

/** Cliente del contrato: reenvía la instancia completa y conserva el 400 explicable. */
export async function postCompareTour(
  request: TourRequest,
  signal?: AbortSignal,
): Promise<TourResponse> {
  const base = import.meta.env.VITE_API_BASE_URL ?? ''
  const response = await fetch(`${base}${COMPARE_TOUR_PATH}`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(request),
    signal,
  })
  const body: unknown = await response.json()

  if (!response.ok) {
    const error = (body ?? {}) as {
      error?: string
      message?: string
      details?: ApiErrorDetails
    }
    throw new ApiRequestError(
      error.error ?? 'INVALID_REQUEST',
      error.message ?? 'La API rechazó la petición.',
      error.details ?? {},
    )
  }
  return body as TourResponse
}
