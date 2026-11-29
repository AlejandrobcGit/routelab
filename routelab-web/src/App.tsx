import { QueryClient, QueryClientProvider } from '@tanstack/react-query'
import { useCallback, useEffect, useRef, useState } from 'react'
import { GraphEditor } from './graph/GraphEditor'
import { PathSelection } from './graph/PathSelection'
import { ResultPanel } from './graph/ResultPanel'
import type { GraphData } from './graph/types'
import { useShortestPath } from './graph/useShortestPath'
import './App.css'

const queryClient = new QueryClient()

function ShortestPathScreen() {
  const [graph, setGraph] = useState<GraphData>({ nodes: [], edges: [] })
  const [origin, setOrigin] = useState('')
  const [destination, setDestination] = useState('')
  const mutation = useShortestPath()
  const result = mutation.data ?? null
  // Se deriva del resultado: `reset()` al editar o un nuevo cálculo lo deja vacío sin effects.
  const highlight = mutation.isPending || result?.status !== 'SOLVED' ? [] : result.path

  // Referencias estables: el efecto de GraphEditor no debe renotificar en cada render.
  const endpoints = useRef({ origin, destination })
  const reset = useRef(mutation.reset)
  useEffect(() => {
    endpoints.current = { origin, destination }
    reset.current = mutation.reset
  }, [origin, destination, mutation.reset])

  const handleGraphChange = useCallback((next: GraphData) => {
    setGraph(next)
    const ids = new Set(next.nodes.map((node) => node.id))
    if (endpoints.current.origin !== '' && !ids.has(endpoints.current.origin)) {
      setOrigin('')
    }
    if (endpoints.current.destination !== '' && !ids.has(endpoints.current.destination)) {
      setDestination('')
    }
    // Una ruta calculada sobre un grafo que ya cambió no es válida (plan.md §3, T15).
    reset.current()
  }, [])

  return (
    <main>
      <h1>RouteLab — Graph</h1>
      <GraphEditor onChange={handleGraphChange} highlightPath={highlight} />
      <PathSelection
        nodes={graph.nodes.map((node) => node.id)}
        origin={origin}
        destination={destination}
        onOriginChange={setOrigin}
        onDestinationChange={setDestination}
        onCalculate={() => mutation.mutate({ graph, origin, destination })}
        disabled={mutation.isPending}
      />
      <ResultPanel result={result} error={mutation.error} pending={mutation.isPending} />
    </main>
  )
}

export default function App() {
  return (
    <QueryClientProvider client={queryClient}>
      <ShortestPathScreen />
    </QueryClientProvider>
  )
}
