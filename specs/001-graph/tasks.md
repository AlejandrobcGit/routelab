# Tareas 001 — Graph

Convención: una tarea por commit. Marcar solo si sus tests pasan.

## Preparación
- [x] **T01** Crear proyecto Maven multi-módulo (`routing-engine`, `routelab-api`) y proyecto `routelab-web` (Vite + React + TS). Verifica: `mvn test` y `npm run dev` arrancan vacíos.
- [x] **T02** Configurar regla que impida imports de Spring y JPA en `routing-engine` mediante un test JUnit de escaneo de fuentes (sin dependencias nuevas). Valida **RNF-1**.

## Motor
- [x] **T03** Modelo `Graph`, `Node`, `Edge` con validaciones (nombre único y no vacío, peso finito ≥ 0, nodos existentes, sin duplicados ni bucles). Valida **RF-1, RF-2, RF-3, CA-4, CA-5, CA-6**.
- [x] **T04** Tests del modelo: construcción del grafo de referencia, rechazos, casos límite.
- [x] **T05** `ShortestPathResult` y `PathStatus` según `data-model.md`.
- [x] **T06** `DijkstraSolver` con `PriorityQueue`. Valida **CA-1, RF-8**.
- [x] **T07** Tests del solver: CA-2, CA-3, CA-9, empates, peso 0, grafo lineal (ver `docs/algorithms/dijkstra.md` §7).
- [x] **T08** Comprobar cobertura ≥ 80 % del motor. Valida **RNF-4**.

## API
- [x] **T09** DTOs y `GraphMapper` según `contracts/api.md`.
- [x] **T10** `GraphController` + `ApiExceptionHandler` (400 con códigos de error). Valida **CA-7**.
- [x] **T11** Tests de integración: 200 con camino, 200 `NO_PATH`, 400 por cada código.
- [x] **T12** Comprobar rendimiento con 1 000 nodos / 5 000 aristas. Valida **RNF-2**.

## Frontend
- [x] **T13** Editor: crear/eliminar nodos (clic) y aristas con peso. Valida **US-1, RF-6**.
- [x] **T14** Selección de origen/destino y llamada a la API con TanStack Query. Valida **US-2**.
- [x] **T15** Resaltado de la ruta y panel de resultado (coste, o motivo de error). Valida **US-3, US-4, CA-8**.
- [x] **T16** Tests de componentes adicionales (`ResultPanel` y resaltado en aislamiento).

## Cierre
- [x] **T17** Ejecutar la verificación manual (spec §9) y anotar resultados.
- [ ] **T18** `/analyze 1` sin hallazgos graves.
- [ ] **T19** `/close-phase 1` → actualizar `docs/roadmap.md` y "Fase activa" en `AGENTS.md`.

## Trazabilidad

| Criterio | Tareas |
|---|---|
| RF-1, RF-2, RF-3 | T03, T04 |
| RF-4, RF-5 | T05, T11, T15 |
| RF-6 | T13 |
| RF-7 | T15, T16, T17 |
| RF-8 | T06, T07 |
| RNF-1 | T02 |
| RNF-2 | T12 |
| RNF-3 | T07, T11 |
| RNF-4 | T08 |
| CA-1 | T06, T07 |
| CA-2, CA-3, CA-9 | T07 |
| CA-4, CA-5, CA-6 | T03, T04 |
| CA-7 | T10, T11 |
| CA-8 | T15, T16, T17 |
