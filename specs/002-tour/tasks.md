# Tareas 002 — Tour

Convención: una tarea por commit. Marcar solo si sus tests pasan.

Referencias: `spec.md`, `plan.md`, `data-model.md`, `contracts/api.md` y `docs/algorithms/`.

Documentación previa (ya revisada y commiteada): `docs/algorithms/brute-force-tsp.md`, `nearest-neighbor.md` y `two-opt.md`. Cada tarea de implementación la referencia; no se implementa ningún algoritmo sin su documento.

## Preparación

- [x] **T01** Crear el paquete `com.routelab.engine.tour` y los tipos base: `TourStatus`, `TourStrategy`, `TourErrorCode` e `InvalidTourException` (código estable, mensaje, elemento ofensor y `details` inmutables). Verifica que los enums contienen exactamente los valores del contrato y que la excepción conserva sus datos. Valida **RF-1, RF-2**.

## Motor

- [x] **T02** Implementar `TourInstance` y `TourInstance.fromRows(...)`: `strip()` de nombres, unicidad, forma `(N+1)×(N+1)`, celdas `null`, `NaN`/infinito, negativas, diagonal, simetría y precedencia del orden de validación de `data-model.md`. Valida **RF-1, CA-9, CA-10**.
- [x] **T03** Implementar `Tour`, `TourLeg` y `TourResult`: `Tour` guarda `stops` + `legs` y deriva `totalDistance()`; `TourResult` delega en `tour`, valida `SOLVED`/`REJECTED` y hace inmutable `details`. Valida **RF-5, CA-4, CA-8**.
- [x] **T04** Implementar `RouteOptimizer` y `BruteForceOptimizer` con `next_permutation` lexicográfico sobre destinos ordenados, mejora estricta con `EPS = 1e-9` al comparar totales, límite de 10 destinos, rechazo explicativo y cero/un destino. Doc: `docs/algorithms/brute-force-tsp.md`. Valida **RF-2, RF-3, CA-1, CA-3, CA-5, CA-10**.
- [x] **T05** Implementar `NearestNeighborOptimizer`: pendientes ordenados por nombre, comparación `<` estricta, cero/un destino. Doc: `docs/algorithms/nearest-neighbor.md`. Valida **RF-2, CA-2, CA-3, CA-10**.
- [x] **T06** Implementar `NearestNeighborTwoOptOptimizer`: mejor mejora por pasada, `δ` en O(1), `EPS = 1e-9`, desempate lexicográfico sin copiar la ruta y parada con `δ < −EPS`. Doc: `docs/algorithms/two-opt.md`. Valida **RF-2, CA-3, RNF-1, RNF-4**.

## Tests del motor

- [x] **T07** Tests de `TourInstance`: matriz válida, cada código de error con sus `details` (`EMPTY_DEPOT`, `EMPTY_DESTINATION_NAME`, `DUPLICATE_NAME`, `DISTANCE_MATRIX_SHAPE`, `MISSING_DISTANCE`, `INVALID_DISTANCE`, `NEGATIVE_DISTANCE`, `NON_ZERO_DIAGONAL`, `ASYMMETRIC_DISTANCE`), precedencia (fila corta, celda nula, fila nula), nombres con espacios y duplicados, `["A", "a"]`, cero destinos y distancias decimales. Valida **RF-1, CA-9, CA-10, RNF-4**.
- [x] **T08** Tests de `Tour` y `TourResult`: suma de tramos igual al total, `REJECTED` devuelve `0` y `[]`, invariantes de `SOLVED`, inmutabilidad de `details` y estructura de la ruta. Valida **RF-5, CA-4, CA-8**.
- [x] **T09** Tests de `BruteForceOptimizer`: referencia 80 (`A→B→D→C→A`), comparación 19 (`A→C→B→D→A`), contraejemplo de 4 destinos con óptimo 30, límite 10/11, cero/un destino y determinismo. Valida **CA-1, CA-3, CA-5, CA-7, CA-10**.
- [x] **T10** Tests de `NearestNeighborOptimizer`: referencia 80, comparación 21 (`A→D→C→B→A`), empates, determinismo y que nunca es mejor que el óptimo en instancias pequeñas. Valida **CA-2, CA-3, CA-7**.
- [x] **T11** Tests de 2-opt: comparación 19 (`A→D→B→C→A`), nunca empeora, óptimo local 10 frente a 9, empates, cero/un destino, decimales y determinismo. Valida **CA-3, CA-7, CA-10, RNF-4**.
- [x] **T12** Tests de propiedades y decimales: heurística nunca mejor que el óptimo en ≤ 8 nodos; 2-opt nunca empeora; matriz decimal `1.5/2.25/3.75/0.5/1.25/2.5` → 7.5/8.25/7.5; suma de tramos con tolerancia `1e-9`. Valida **RNF-4, CA-8**.
- [x] **T13** Comprobar la cobertura del motor con `mvn -pl routing-engine verify` y JaCoCo ≥ 80 %. Verificar que `routing-engine/pom.xml` no ha añadido dependencias. Valida **RNF-5, RNF-6**.

## API

- [x] **T14** Implementar los DTOs `TourRequest`, `TourResponse`, `TourResultResponse` y `TourLegResponse`, con `@JsonInclude` (`reason` `NON_NULL`, `details` `NON_EMPTY`). Valida **RF-4, RF-5, RNF-4**.
- [x] **T15** Implementar `TourMapper`: request ↔ `TourInstance.fromRows(...)` y `TourResult` ↔ DTO, incluyendo `elapsedMillis` como parámetro del servicio. Valida **RF-4, RNF-4**.
- [x] **T16** Implementar `TourComparisonService`: orden fijo de las tres estrategias, una única instancia compartida, `System.nanoTime()` alrededor de cada `optimize` y redondeo a 3 decimales de ms. Valida **RF-2, RNF-3, RNF-4**.
- [x] **T17** Implementar `TourController` (`POST /api/tour/compare`) y ampliar `ApiExceptionHandler` para `InvalidTourException` (400 `{error, message, details}`) e `INVALID_REQUEST`. Valida **RF-1, RF-4, CA-6, CA-9**.
- [x] **T18** Tests del `TourMapper`: matriz ↔ `TourInstance`, `TourResult` ↔ DTO, `destinations`/`distances` nulos → `INVALID_REQUEST`, celdas nulas y decimales. Valida **CA-9, RNF-4**.
- [x] **T19** Tests de integración con `RestTestClient`: 200 con tres filas, 200 con una fila `REJECTED`, 400 para cada código de `TourErrorCode`, 400 `INVALID_REQUEST` (cuerpo ausente/malformado y campos nulos), `elapsedMillis` finito, `SOLVED` sin `reason`/`details`, decimales, determinismo con dos peticiones idénticas y `RNF-3` (misma instancia). Valida **CA-5, CA-6, CA-7, CA-9, RNF-1, RNF-3, RNF-4**.
- [x] **T20** Test de rendimiento `RNF-2`: 10 destinos, 1 calentamiento + 5 mediciones con `System.nanoTime()` sobre la respuesta HTTP completa, mediana < 2 s y fila de fuerza bruta en `SOLVED`. Valida **RNF-2**.

## Frontend

- [x] **T21** Crear `types.ts`, `api.ts` y `useCompareTour.ts`; extraer `ApiRequestError` a `src/api/` y reexportarlo desde `graph/api.ts`; llamada con TanStack Query. Valida **RF-6, CA-6**.
- [x] **T22** Implementar `TourEditor.tsx`: rejilla editable con depósito fijo, triángulo superior, matriz simétrica, añadir/quitar destinos, aviso no bloqueante al 11.º y validación básica. Valida **RF-1, RF-6, CA-5**.
- [x] **T23** Implementar `ComparisonTable.tsx`: tres filas con estrategia, ruta, distancia y tiempo; fila `REJECTED` con motivo. Valida **RF-4, CA-6**.
- [x] **T24** Implementar `LegPanel.tsx`: tramos con su distancia y suma igual al total. Valida **RF-5, CA-8**.
- [x] **T25** Implementar `TourErrorPanel.tsx`: 400 con código, mensaje y `details`, `role="alert"` y ocultación de la tabla de comparación. Valida **CA-9**.
- [x] **T26** Integrar la vista Tour en `App.tsx` (selector o pestaña Graph/Tour) usando `TourEditor`, `ComparisonTable`, `LegPanel` y `TourErrorPanel`; editar la instancia limpia error y resultados. Valida **RF-6, CA-6**.
- [x] **T27** Tests de frontend (Vitest + RTL): matriz triangular, tres filas, fila rechazada, panel de error con `details`, error de red, edición que limpia, suma de tramos y estado vacío con botón deshabilitado. Valida **CA-6, CA-8, CA-9, RF-6**.

## Cierre

- [x] **T28** Verificar la §9 de la spec con las suites automáticas `TourAcceptanceTest` (API real) y `TourAcceptance.test.tsx` (vista Tour), dejando el repaso visual en navegador como comprobación final: instancia vacía, matriz de referencia (80/80/80), matriz de comparación (21/19), 11 destinos, solo depósito y edición de una distancia con detalle de tramos; anotar los resultados. Valida **CA-1, CA-2, CA-3, CA-4, CA-5, CA-6, CA-8, CA-10**.
- [x] **T29** Corregir H1: devolver `REJECTED` por estrategia cuando la suma de tramos desborda a `Infinity`, con motivo y `details`; evitar el `500` y la serialización de valores no finitos. Tests en motor y API. Valida **CA-11, RF-5, RNF-4**.
- [x] **T30** Ejecutar `/analyze 2` y corregir los hallazgos graves. Valida la cobertura final de **CA-1…CA-11, RF-1…RF-6 y RNF-1…RNF-6**.
- [x] **T31** Ejecutar `/close-phase 2`: actualizar `docs/roadmap.md` y la fase activa de `AGENTS.md`. Cierre de fase: la aplicación queda ejecutable y demostrable (**P1** de la constitución).

## Trazabilidad

| Criterio | Tareas |
|---|---|
| RF-1 | T02, T07, T17, T22 |
| RF-2 | T01, T04, T05, T06, T16 |
| RF-3 | T04, T09 |
| RF-4 | T14, T15, T16, T17, T19, T23 |
| RF-5 | T03, T08, T14, T24, T27, T29 |
| RF-6 | T21, T22, T26, T27 |
| RNF-1 | T04, T05, T06, T09, T10, T11, T19 |
| RNF-2 | T20 |
| RNF-3 | T16, T19 |
| RNF-4 | T06, T07, T11, T12, T14, T15, T18, T19, T29 |
| RNF-5 | T13 |
| RNF-6 | T01, T04, T05, T06, T13 |
| CA-1 | T04, T09, T28 |
| CA-2 | T05, T10, T28 |
| CA-3 | T04, T05, T06, T09, T10, T11, T28 |
| CA-4 | T03, T08, T09, T10, T11, T28 |
| CA-5 | T04, T09, T19, T22, T23, T28 |
| CA-6 | T17, T19, T21, T23, T26, T27, T28 |
| CA-7 | T06, T09, T10, T11, T19 |
| CA-8 | T03, T08, T12, T24, T27, T28 |
| CA-9 | T02, T07, T17, T18, T19, T25, T27 |
| CA-10 | T02, T04, T05, T06, T07, T09, T10, T11, T28 |
| CA-11 | T29 |
