import { QueryClient, QueryClientProvider } from '@tanstack/react-query'
import { useCallback, useEffect, useRef, useState } from 'react'
import { GraphEditor } from './graph/GraphEditor'
import { PathSelection } from './graph/PathSelection'
import { ResultPanel } from './graph/ResultPanel'
import type { GraphData } from './graph/types'
import { useShortestPath } from './graph/useShortestPath'
import { ComparisonTable } from './tour/ComparisonTable'
import { LegPanel } from './tour/LegPanel'
import { TourEditor } from './tour/TourEditor'
import { TourErrorPanel } from './tour/TourErrorPanel'
import { useCompareTour } from './tour/useCompareTour'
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

function TourScreen() {
  const mutation = useCompareTour()
  const results = mutation.data?.results ?? []
  const solved = results.filter((result) => result.status === 'SOLVED')

  return (
    <main>
      <h1>RouteLab — Tour</h1>
      <TourEditor
        onChange={() => mutation.reset()}
        onCompare={(draft) => mutation.mutate(draft)}
        pending={mutation.isPending}
      />
      {mutation.error !== null ? (
        <TourErrorPanel error={mutation.error} />
      ) : (
        <>
          <ComparisonTable results={results} />
          {solved.map((result) => (
            <LegPanel key={result.strategy} result={result} />
          ))}
        </>
      )}
    </main>
  )
}

export default function App() {
  const [view, setView] = useState<'graph' | 'tour'>('graph')

  return (
    <QueryClientProvider client={queryClient}>
      <nav className="view-switch" aria-label="Vistas">
        <button type="button" aria-pressed={view === 'graph'} onClick={() => setView('graph')}>
          Graph
        </button>
        <button type="button" aria-pressed={view === 'tour'} onClick={() => setView('tour')}>
          Tour
        </button>
      </nav>
      {view === 'graph' ? <ShortestPathScreen /> : <TourScreen />}
    </QueryClientProvider>
  )
}
