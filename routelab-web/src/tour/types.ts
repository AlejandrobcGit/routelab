import type { ApiErrorDetails } from '../api/ApiRequestError'

export type TourRequest = {
  depot: string
  destinations: string[]
  distances: number[][]
}

export type TourStrategy =
  | 'BRUTE_FORCE'
  | 'NEAREST_NEIGHBOR'
  | 'NEAREST_NEIGHBOR_TWO_OPT'

export type TourLeg = {
  from: string
  to: string
  distance: number
}

export type TourSolvedResult = {
  strategy: TourStrategy
  status: 'SOLVED'
  tour: string[]
  totalDistance: number
  elapsedMillis: number
  legs: TourLeg[]
}

export type TourRejectedResult = {
  strategy: TourStrategy
  status: 'REJECTED'
  tour: null
  totalDistance: number
  elapsedMillis: number
  legs: TourLeg[]
  reason: string
  details: ApiErrorDetails
}

/** Fila del contrato: `SOLVED` trae ruta y `REJECTED` trae motivo y `details`. */
export type TourResult = TourSolvedResult | TourRejectedResult

export type TourResponse = {
  depot: string
  results: TourResult[]
}
