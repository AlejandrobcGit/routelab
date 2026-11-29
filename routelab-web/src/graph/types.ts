/** Modelo del editor (Fase 1). El DTO de la API se añadirá en T14. */
export type GraphNode = {
  id: string
  x: number
  y: number
}

export type GraphEdge = {
  from: string
  to: string
  weight: number
}

export type GraphData = {
  nodes: GraphNode[]
  edges: GraphEdge[]
}
