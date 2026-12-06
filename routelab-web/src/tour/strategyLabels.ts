import type { TourStrategy } from './types'

export const STRATEGY_LABELS: Record<TourStrategy, string> = {
  BRUTE_FORCE: 'Fuerza bruta',
  NEAREST_NEIGHBOR: 'Nearest Neighbor',
  NEAREST_NEIGHBOR_TWO_OPT: 'Nearest Neighbor + 2-opt',
}
