# Roadmap

Regla: cada fase termina con una aplicación funcional, ejecutable y demostrable.

Estados: ⬜ Pendiente · 🟦 Spec en borrador · 🟨 En curso · ✅ Completada

| # | Fase | Problema introducido | Tecnología nueva | Resultado funcional | Spec | Estado |
|---|---|---|---|---|---|---|
| 1 | **Graph** | Camino mínimo (Dijkstra) | Java, Spring Boot, React, JUnit | Encontrar y visualizar el camino de menor coste en un grafo | `specs/001-graph` | ✅ |
| 2 | **Tour** | TSP | — | Recorrido completo desde el depósito + comparador de algoritmos | `specs/002-tour` | 🟦 |
| 3 | **Maps** | Ubicaciones reales, distancia por carretera | Leaflet, OSM, PostgreSQL, PostGIS, Flyway | Introducir ubicaciones reales y ver rutas en un mapa | `specs/003-maps` | 🟦 |
| 4 | **Fleet** | VRP | — | Rutas separadas por vehículo, cada una con su color | `specs/004-fleet` | 🟦 |
| 5 | **Capacity** | CVRP | — | Optimizar sin superar capacidades, con explicación de fallos | `specs/005-capacity` | 🟦 |
| 6 | **Time** | VRPTW | — | Rutas que respetan capacidades y ventanas horarias | `specs/006-time` | 🟦 |
| 7 | **Cost** | Optimización multiobjetivo por coste | — | Buscar la solución económicamente más conveniente | `specs/007-cost` | 🟦 |
| 8 | **Optimizer** | Propio vs solver | Solver especializado | Estrategias compitiendo sobre el mismo problema | `specs/008-optimizer` | 🟦 |
| 9 | **Jobs & Performance** | Ejecución asíncrona | Concurrencia, caché, métricas | Optimizaciones largas en segundo plano | `specs/009-jobs` | 🟦 |
| 10 | **Final** | Consolidación | Docker, CI/CD, observabilidad | Plataforma completa | `specs/010-final` | 🟦 |

## Evolución

```
V1  Graph      Dijkstra
V2  Tour       TSP + Nearest Neighbor + 2-opt
V3  Maps       mapas reales + PostgreSQL + PostGIS
V4  Fleet      varios vehículos + VRP
V5  Capacity   CVRP
V6  Time       VRPTW
V7  Cost       optimización por coste y objetivos
V8  Optimizer  algoritmos propios frente a solver
V9  Jobs       asincronía + concurrencia + rendimiento
V10 Final      plataforma completa
```

## Política

- Las specs de las fases 2–10 son **borradores** orientativos. Se refinan con `/specify N` justo antes de empezar cada fase.
- Al cerrar una fase con `/close-phase N` se actualiza esta tabla y la "Fase activa" de `AGENTS.md`.
