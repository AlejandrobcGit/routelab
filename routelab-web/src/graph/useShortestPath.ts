import { useMutation } from '@tanstack/react-query'
import { postShortestPath, toShortestPathRequest } from './api'
import type { GraphData } from './types'

export type ShortestPathInput = {
  graph: GraphData
  origin: string
  destination: string
}

/**
 * POST `/api/graph/shortest-path` como mutación: no es una consulta idempotente y necesitamos
 * estados `pending`/`error` y cancelación (plan.md §3, decisión T14).
 */
export function useShortestPath() {
  return useMutation({
    mutationFn: ({ graph, origin, destination }: ShortestPathInput) =>
      postShortestPath(toShortestPathRequest(graph, origin, destination)),
  })
}
