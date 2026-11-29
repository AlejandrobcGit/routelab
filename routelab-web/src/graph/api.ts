import type { GraphData } from './types'

export const SHORTEST_PATH_PATH = '/api/graph/shortest-path'

export type ShortestPathRequest = {
  nodes: string[]
  edges: { from: string; to: string; weight: number }[]
  origin: string
  destination: string
}

export type SolvedResponse = {
  status: 'SOLVED'
  path: string[]
  totalCost: number
  reason?: undefined
}

export type NoPathResponse = {
  status: 'NO_PATH'
  path: string[]
  totalCost: number
  reason: string
}

export type ShortestPathResponse = SolvedResponse | NoPathResponse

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

/** Las coordenadas del editor no forman parte del contrato HTTP. */
export function toShortestPathRequest(
  graph: GraphData,
  origin: string,
  destination: string,
): ShortestPathRequest {
  return {
    nodes: graph.nodes.map((node) => node.id),
    edges: graph.edges.map(({ from, to, weight }) => ({ from, to, weight })),
    origin,
    destination,
  }
}

export async function postShortestPath(
  request: ShortestPathRequest,
  signal?: AbortSignal,
): Promise<ShortestPathResponse> {
  const base = import.meta.env.VITE_API_BASE_URL ?? ''
  const response = await fetch(`${base}${SHORTEST_PATH_PATH}`, {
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
  return body as ShortestPathResponse
}
