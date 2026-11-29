import { QueryClient, QueryClientProvider } from '@tanstack/react-query'
import { useCallback, useEffect, useRef, useState } from 'react'
import { ApiRequestError } from './graph/api'
import { GraphEditor } from './graph/GraphEditor'
import { PathSelection } from './graph/PathSelection'
import type { GraphData } from './graph/types'
import { useShortestPath } from './graph/useShortestPath'
import './App.css'

const queryClient = new QueryClient()

function ShortestPathScreen() {
  const [graph, setGraph] = useState<GraphData>({ nodes: [], edges: [] })
  const [origin, setOrigin] = useState('')
  const [destination, setDestination] = useState('')
  const mutation = useShortestPath()

  // Referencia estable: el efecto de GraphEditor no debe renotificar en cada render.
  const endpoints = useRef({ origin, destination })
  useEffect(() => {
    endpoints.current = { origin, destination }
  }, [origin, destination])

  const handleGraphChange = useCallback((next: GraphData) => {
    setGraph(next)
    const ids = new Set(next.nodes.map((node) => node.id))
    if (endpoints.current.origin !== '' && !ids.has(endpoints.current.origin)) {
      setOrigin('')
    }
    if (endpoints.current.destination !== '' && !ids.has(endpoints.current.destination)) {
      setDestination('')
    }
  }, [])

  const result = mutation.data
  const error = mutation.error

  return (
    <main>
      <h1>RouteLab — Graph</h1>
      <GraphEditor onChange={handleGraphChange} />
      <PathSelection
        nodes={graph.nodes.map((node) => node.id)}
        origin={origin}
        destination={destination}
        onOriginChange={setOrigin}
        onDestinationChange={setDestination}
        onCalculate={() => mutation.mutate({ graph, origin, destination })}
        disabled={mutation.isPending}
      />
      {mutation.isPending && <p>Calculando…</p>}
      {result?.status === 'SOLVED' && (
        <p>
          Coste: {result.totalCost} · {result.path.join(' → ')}
        </p>
      )}
      {result?.status === 'NO_PATH' && <p>{result.reason}</p>}
      {error instanceof ApiRequestError && (
        <p role="alert">
          {error.code}: {error.message}
        </p>
      )}
      {error !== null && !(error instanceof ApiRequestError) && (
        <p role="alert">No se pudo conectar con la API.</p>
      )}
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
