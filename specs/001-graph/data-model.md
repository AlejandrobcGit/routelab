# Modelo de datos — Fase 1

## Motor (`routing-engine`)

```
Graph
├── nodes: Set<Node>
├── adjacency: Map<NodeId, List<Edge>>
├── addNode(name)
├── addEdge(from, to, weight)      // crea los dos arcos
└── neighbors(nodeId): List<Edge>

Node
└── id: String            // único, no vacío (trim)

Edge   (arco interno)
├── to: NodeId
└── weight: double        // >= 0

ShortestPathResult
├── status: SOLVED | NO_PATH
├── path: List<NodeId>    // vacío si NO_PATH
├── totalCost: double     // 0 si NO_PATH
└── reason: String        // texto legible; obligatorio y no vacío si NO_PATH; null/omitido si SOLVED
```

## Invariantes

- Nombres de nodo únicos y no vacíos.
- Toda arista referencia nodos existentes.
- Peso ≥ 0 y finito (no `NaN`, no infinito).
- Sin bucles ni aristas duplicadas: ambos se rechazan con motivo (PA-1 y PA-2 cerradas).

## Validación

Se valida al **construir** el grafo (fallo rápido con `InvalidGraphException` que lleva el motivo y el elemento ofensor). El solver puede asumir un grafo válido.
