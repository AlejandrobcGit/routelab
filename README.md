# RouteLab

Plataforma para **diseñar, calcular, comparar y optimizar rutas de reparto** para uno o varios vehículos.

RouteLab tiene un doble objetivo:

- **Aplicación:** dado un depósito, una flota y un conjunto de entregas, encontrar cómo distribuirlas y ordenarlas con el menor coste posible respetando las restricciones.
- **Laboratorio técnico:** aprender y aplicar grafos, TSP/VRP, heurísticas, Java, Spring Boot, React, PostgreSQL/PostGIS, testing, arquitectura y procesamiento asíncrono.

## Metodología: Spec-Driven Development

Las especificaciones en Markdown son la **fuente de verdad**. El código se deriva de ellas, no al revés.

```
constitution.md  →  reglas del proyecto (una vez)
specs/00X-fase/  →  spec → plan → tasks → implementación
```

Flujo por fase (comandos de OpenCode en `.opencode/commands/`):

```
/specify N  →  revisión humana de spec.md
/plan N     →  revisión humana de plan.md
/tasks N
/implement  →  repetir tarea a tarea
/analyze N  →  comprobar coherencia
/close-phase N
```

## Mapa de documentos

| Ruta | Contenido |
|---|---|
| `constitution.md` | Principios no negociables |
| `AGENTS.md` | Instrucciones para OpenCode |
| `docs/product.md` | Visión, dominio, función objetivo, restricciones, fuera de alcance |
| `docs/roadmap.md` | Las 10 fases y su estado |
| `docs/tech.md` | Stack técnico |
| `docs/glossary.md` | Glosario (TSP, VRP, CVRP, VRPTW...) |
| `docs/decisions/` | ADRs (decisiones de arquitectura) |
| `docs/algorithms/` | Un documento por algoritmo, previo a su implementación |
| `specs/` | Una carpeta por fase: `spec.md`, `plan.md`, `tasks.md`... |
| `.opencode/skills/` | Skills del flujo SDD y de conocimiento (fuente de verdad) |
| `.opencode/commands/` | Comandos de barra para OpenCode (cargan las skills por ID) |
| `docs/setup.md` | Guía de arranque: crear el esqueleto del proyecto |

## Estado

Fase activa: **003 — Maps** (spec en borrador; siguiente paso `/specify 3`). Ver `docs/roadmap.md`.

**Fase 2 — Tour completada:** comparador de TSP con fuerza bruta, Nearest Neighbor y 2-opt sobre la misma instancia, con ruta, distancia, tiempos y tramos explicables. Aprendizajes: la fuerza bruta hace de oráculo, pero su coste factorial obliga a fijar un límite explícito (10 destinos); las heurísticas deben medirse contra el óptimo y 2-opt solo acepta mejoras estrictas; rechazar por estrategia los totales no finitos convierte un 500 opaco en un resultado explicable; la verificación manual y los tests de aceptación encontraron los extremos que los tests unitarios no cubrían.

**Fase 1 — Graph completada:** Dijkstra propio sobre un grafo no dirigido, expuesto por API REST y editable en una interfaz SVG con resultados explicables. Aprendizajes: validar el grafo al construirlo evita estados inválidos; `PriorityQueue` con reinserción y desempate por nombre da un Dijkstra determinista sin `decrease-key`; separar motor y API permitió probar el algoritmo solo con JUnit; la verificación manual cerró el circuito UI → API.
