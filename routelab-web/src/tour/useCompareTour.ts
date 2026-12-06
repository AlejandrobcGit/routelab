import { useMutation } from '@tanstack/react-query'
import { postCompareTour } from './api'
import type { TourRequest } from './types'

/**
 * POST `/api/tour/compare` como mutación: la instancia cambia con el editor y necesitamos los
 * estados `pending`/`error` de TanStack Query (plan.md §3, T21).
 */
export function useCompareTour() {
  return useMutation({
    mutationFn: (request: TourRequest) => postCompareTour(request),
  })
}
