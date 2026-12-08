# Plan 002 — RouteLab Tour

**Spec:** `spec.md` · **Modelo:** `data-model.md` · **Contrato:** `contracts/api.md` · **Estado:** Aprobado

## 1. Verificación contra la constitución

- [x] **P1** Fase funcional y demostrable → editor de instancia + comparador de las tres estrategias, en la misma aplicación que la Fase 1.
- [x] **P2** Motor desacoplado → todo el TSP vive en `routing-engine` (solo JDK); la API solo orquesta y mapea. Se mantiene el test que prohíbe imports de Spring/JPA en el motor.
- [x] **P3** Algoritmos propios → fuerza bruta, Nearest Neighbor y 2-opt implementados a mano; sin solver (ADR-003).
- [x] **P4** Comprensión previa → `docs/algorithms/brute-force-tsp.md`, `nearest-neighbor.md` y `two-opt.md` creados antes de este plan.
- [x] **P5** Resultados explicables → `TourResult` con `status`, `reason`, `details` y tramos con su distancia; el límite de la fuerza bruta se explica en su propia fila.
- [x] **P6** Tecnología bajo demanda → sin BD, sin mapas, sin JMH, sin colas ni ejecución asíncrona. Endpoint síncrono.
- [x] **P7** Complejidad creciente → sin generación aleatoria ni benchmark dedicado (`PA-6`); la comparación es funcional, no un experimento.
- [x] **P8** La spec es la fuente de verdad → durante la planificación se detectó un error en CA-3; se corrigió primero la spec y luego este plan (§8).

### Decisiones de arquitectura relevantes

**No se requiere ADR.** El contrato `RouteOptimizer` está definido en `data-model.md` §Interfaces y citado en ADR-001 y ADR-003; este plan solo lo materializa. El formato del payload es una decisión de plan, no una arquitectura nueva. No hay proveedor externo, ni solver, ni ejecutor asíncrono que registrar.

## 2. Arquitectura

```
routelab/
├── routing-engine/src/main/java/com/routelab/engine/
│   ├── graph/       (Fase 1, sin cambios)
│   ├── algorithm/   (Fase 1: DijkstraSolver, sin cambios)
│   ├── result/      (Fase 1: ShortestPathResult, sin cambios)
│   └── tour/                            ← nuevo
│       ├── TourInstance                 depósito + destinos + matriz; valida al construir
│       ├── InvalidTourException, TourErrorCode
│       ├── Tour, TourLeg                recorrido y tramos
│       ├── TourResult, TourStatus, TourStrategy
│       ├── RouteOptimizer               contrato común
│       ├── BruteForceOptimizer
│       ├── NearestNeighborOptimizer
│       └── NearestNeighborTwoOptOptimizer
├── routelab-api/src/main/java/com/routelab/api/
│   ├── error/       (Fase 1; ApiExceptionHandler se amplía con InvalidTourException)
│   └── tour/                            ← nuevo
│       ├── TourController               POST /api/tour/compare
│       ├── TourRequest, TourResponse, TourResultResponse, TourLegResponse
│       ├── TourMapper                   DTO ↔ TourInstance / TourResult
│       └── TourComparisonService        ejecuta las 3 estrategias y cronometra
└── routelab-web/src/
    ├── graph/       (Fase 1, sin cambios)
    └── tour/                            ← nuevo
        ├── TourEditor.tsx               rejilla de distancias editable
        ├── ComparisonTable.tsx          tres filas: ruta, distancia, tiempo
        ├── LegPanel.tsx                 tramos de una estrategia
        ├── TourErrorPanel.tsx           rechazo 400: código, mensaje y details
        ├── api.ts, types.ts, useCompareTour.ts
        └── *.css
```

Flujo de datos:

```
React (TourEditor)
   │ POST /api/tour/compare  { depot, destinations, distances }
   ▼
TourController ──► TourMapper ──► TourInstance (valida al construir)
                                        │
                                        ▼
                              TourComparisonService
                    ┌───────────────┼───────────────┐
                    ▼               ▼               ▼
            BruteForceOptimizer   NearestNeighbor   NearestNeighborTwoOpt
                    └───────────────┼───────────────┘
                                    ▼
                        3 × TourResult (sin tiempo)
                                    │  + nanos medidos por el servicio
                                    ▼
                              TourMapper
                                    ▼
React (ComparisonTable + LegPanel) ◄──── JSON
```

Puntos clave del flujo:

- El comparador itera una `List<RouteOptimizer>` con un orden fijo; no hay `if` por estrategia.
- La instancia se valida **una vez** y se comparte entre las tres estrategias (comparación justa, `RNF-3`).
- El tiempo se mide **fuera** del motor, envolviendo cada llamada a `optimize`, de modo que `TourResult` sigue siendo un valor puro y comparable (`CA-7`).
- El DTO de entrada usa tipos anulables (`List<List<Double>>`); `TourMapper` rechaza `destinations`/`distances` nulos (`INVALID_REQUEST`) y entrega las filas a `TourInstance.fromRows(...)`, que aplica el orden de validación (forma → celda `null` → valor) y devuelve la matriz `double[][]` ya validada.
- `ApiRequestError` se extrae a `src/api/` y se reexporta desde `graph/api.ts`, para que `tour/api.ts` no dependa de la feature de grafos.

## 3. Decisiones técnicas

| Decisión | Alternativa descartada | Motivo |
|---|---|---|
| Matriz cuadrada completa `(N+1)×(N+1)` en el payload | Lista de aristas no dirigidas | Con aristas no dirigidas la asimetría **no se puede expresar** y `CA-9` no se podría verificar de extremo a extremo |
| `TourInstance` valida al construir (`InvalidTourException` + `TourErrorCode`) | Validar en el controlador | Mismo patrón que la Fase 1; el motor queda autónomo (P2) y el optimizador puede asumir una entrada correcta |
| Más de 10 destinos = `TourResult` con `REJECTED` (HTTP 200) | Error 400 `TOO_MANY_DESTINATIONS` | `PA-4`: la instancia es válida; el límite es de una estrategia y las heurísticas deben seguir ejecutándose |
| Desbordamiento de la suma: `TourResult.fromTour` devuelve `REJECTED` con `{total:"Infinity", limit:Double.MAX_VALUE}` | Serializar `Infinity` (500) o rechazar la petición completa con 400 | `CA-11`: la instancia es válida; cada estrategia explica su rechazo en su fila y las demás siguen disponibles, con HTTP 200 |
| `RouteOptimizer` con `strategy()` + `optimize(instance)`, sin excepciones de dominio | Interfaz genérica o `switch` por estrategia en el servicio | El comparador trata las tres igual y añadir el solver en la Fase 8 no obliga a tocar el servicio |
| `Tour` guarda `stops` + `legs` y `totalDistance()` se deriva sumándolos; `TourResult` delega en `tour` | Duplicar `totalDistance`/`legs` en `TourResult` | `CA-8` se cumple por construcción y el mapper no puede leer una copia desincronizada |
| Tiempo medido en la API con `System.nanoTime()` y redondeado a 3 decimales de ms (µs) | Medirlo dentro del motor o redondear a entero | Mantiene `TourResult` determinista (`CA-7`); resolución de µs, JSON estable y coherente con «orientativo» (`PA-6`) |
| `destinations: null` y `distances: null` → `INVALID_REQUEST`; `destinations: []` es válido | Tratar `null` como lista vacía | Un array vacío expresa «sin destinos»; un `null` es un campo obligatorio ausente y se detecta en la frontera |
| Precedencia única: forma antes que celda, nombres antes que matriz, valor antes que simetría | Dejar que cada capa decida el orden | El contrato devuelve un código estable y los tests no dependen de la implementación |
| Nombres con `strip()` en el motor; comparación exacta y sensible a mayúsculas | Normalizar en el mapper o comparar sin recortar | `"A"` y `" A "` deben colisionar; el motor es la fuente de verdad (P2) |
| Fuerza bruta: `next_permutation` lexicográfico sobre los destinos ordenados, mejora **estricta con `EPS = 1e-9`** al comparar totales | Enumeración con Heap y desempate posterior | `next_permutation` recorre las permutaciones en orden lexicográfico, así el primer óptimo es el lexicográficamente menor (`PA-5`) sin código de desempate ni memoria extra; `EPS` evita que el inverso gane por redondeo con decimales |
| `TourRequest.distances` como `List<List<Double>>` (anulable); el mapper solo rechaza nulos de forma y `TourInstance.fromRows(...)` valida y convierte a `double[][]` | `double[][]` directo en el DTO o conversión en el mapper | `double` primitivo no puede ser `null`: una celda ausente se perdería como `0.0`. El DTO representa el JSON; el motor concentra la validación (forma → celda → valor) y recibe una matriz ya validada |
| `TourResultResponse` con `@JsonInclude`: `reason` `NON_NULL` y `details` `NON_EMPTY` | Serializar `null`/`{}` en `SOLVED` | Los ejemplos del contrato omiten ambos en `SOLVED`; así el JSON es estable y no aparecen campos vacíos |
| El editor permite añadir el 11.º destino con un aviso no bloqueante; solo la fila de fuerza bruta se rechaza | Bloquear el 11.º destino en la UI | `CA-5` y el paso 4 de la verificación manual exigen comprobar el rechazo desde la interfaz y que las heurísticas sigan respondiendo |
| `ApiExceptionHandler` añade `@ExceptionHandler(InvalidTourException.class)` → 400 `{error, message, details}` | Capturar la excepción en `TourController` | Mismo patrón que la Fase 1: los errores de dominio del motor llegan al 400 del contrato sin que el controlador conozca los códigos |
| El editor valida lo básico (no vacío, sin duplicados, `≥ 0`); `TourErrorPanel` es defensa para clientes de la API | Permitir entradas inválidas para demostrar el 400 desde la UI | `CA-9` se verifica en los tests de la API y el panel con un `ApiRequestError` mockeado; la UI no debe facilitar instancias inválidas |
| Nearest Neighbor: se recorre la lista de pendientes ordenada por nombre y se usa `<` estricto | Recorrer en el orden de inserción | `PA-5` y `CA-7`: el empate no depende de cómo se escribió la instancia |
| 2-opt: **mejor mejora** por pasada, `δ` en O(1), tolerancia `1e-9`, desempate lexicográfico sin copiar la ruta, parada con `δ < −EPS` | *First-improvement* | Es lo que describe `PA-5` y lo que produce `A→D→B→C→A` en `CA-3`; con tolerancia se evitan ciclos de coste cero y falsas mejoras por redondeo; el desempate compara rutas en O(N) con O(1) de espacio extra |
| 2-opt solo sobre matrices simétricas | Adaptar la fórmula a matrices dirigidas | La ganancia de invertir un tramo cambia de sentido en cada arco interior; la fase rechaza asimétricas (`PA-2`) |
| Endpoint síncrono | Job asíncrono con cola y sondeo | 10 destinos caben de sobra en el presupuesto de `RNF-2`; una cola sería infraestructura sin necesidad (P6) |
| Sin `spring-boot-starter-validation` | Añadir el starter y anotar los DTO | Las reglas son de dominio y viven en el motor, igual que en la Fase 1 |
| El editor solo pide el **triángulo superior** y rellena la matriz simétrica | Pedir la matriz entera y rechazar asimetrías en la UI | El usuario no puede introducir una asimetría por accidente; la validación del motor sigue existiendo para clientes de la API |
| Vista nueva en lugar de reutilizar el editor de grafos | Añadir la matriz al SVG de la Fase 1 | Un diagrama de nodos no representa una matriz; el mapa llega en la Fase 3 |
| Sin dependencias nuevas en Maven ni npm | Añadir herramientas de benchmark o UI | JaCoCo, JUnit, TanStack Query, Vitest y RTL ya están instalados desde la Fase 1 (P6) |

## 4. Complejidad esperada

| Algoritmo | Tiempo | Espacio | Detalle |
|---|---|---|---|
| Fuerza bruta | O(N! · N) | O(N) | `N` = destinos. Con N = 10: 3 628 800 recorridos × 11 tramos ≈ 40 M sumas |
| Nearest Neighbor | O(N²) | O(N) | `N` pasos, cada uno recorre los pendientes |
| NN + 2-opt | O(N² · P) típico; O(N³ · P) peor caso | O(N) | O(N²) para `δ`; el desempate lexicográfico compara rutas en O(N) con O(1) extra y puede añadir un factor `N`; `P` pasadas hasta el óptimo local |

La complejidad de la fuerza bruta es la que justifica el límite de 10 destinos y el mensaje explicativo de `CA-5`. Detalle y ejemplos en `docs/algorithms/`.

## 5. Estrategia de pruebas

### Motor (`routing-engine`)

- Tests unitarios con matrices de referencia y el cálculo a mano en un comentario (skill `routing-tests`):
  - `CA-1` fuerza bruta en la matriz de referencia → `A→B→D→C→A`, 80.
  - `CA-2` NN en la matriz de referencia → 80, nunca mejor que el óptimo.
  - `CA-3` en la matriz de comparación: NN 21 (`A→D→C→B→A`), NN + 2-opt 19 (`A→D→B→C→A`) y fuerza bruta 19 (`A→C→B→D→A`, la ruta óptima lexicográficamente menor).
  - `RNF-4` distancias decimales: matriz `A-B 1.5`, `A-C 2.25`, `A-D 3.75`, `B-C 0.5`, `B-D 1.25`, `C-D 2.5` → fuerza bruta 7.5 (`A→B→D→C→A`, conservando el orden lexicográfico con `EPS`), NN 8.25 (`A→B→C→D→A`), 2-opt 7.5 (`A→B→D→C→A`); suma de tramos igual a `totalDistance` con tolerancia `1e-9`.
  - `CA-4` estructura de toda ruta: empieza y acaba en el depósito, cada destino una vez.
  - `CA-5` 11 destinos → `REJECTED` con `details {destinations: 11, limit: 10}`; 10 destinos → `SOLVED`.
  - `CA-7` dos ejecuciones devuelven la misma ruta y distancia.
  - `CA-8` suma de tramos igual a `totalDistance`.
  - `CA-9` cada código de error con su par ofensor (negativa, celda nula, asimétrica, diagonal, duplicados); fila corta o nula → `DISTANCE_MATRIX_SHAPE` con `row`.
  - Precedencia: fila corta → `DISTANCE_MATRIX_SHAPE`; `null` en matriz correcta → `MISSING_DISTANCE`; fila nula → `DISTANCE_MATRIX_SHAPE` con `row`.
  - Nombres: `depot "A"` + destino `" A "` → `DUPLICATE_NAME`; `["B", " B "]` → `DUPLICATE_NAME`; `[" "]` → `EMPTY_DESTINATION_NAME`; `[" B "]` se guarda como `"B"` y la respuesta muestra `"B"`; `["A", "a"]` es válido.
  - `CA-10` cero destinos → `[depot]`, 0; un destino → `depot→X→depot`, `2·d`.
  - `CA-11` total no finito → `REJECTED` con motivo y `details`; un tramo enorme con total finito sigue en `SOLVED`; caso mixto con la fuerza bruta resuelta y las heurísticas rechazadas.
- Propiedades: la heurística nunca es mejor que el óptimo en instancias de ≤ 8 nodos; 2-opt nunca empeora la ruta de partida.
- Contraejemplos documentados como test: 2-opt atrapado en 10 frente al óptimo 9 (`docs/algorithms/two-opt.md` §6); fuerza bruta de 4 destinos que distingue `next_permutation` de Heap, con óptimo 30 en `A→B→E→D→C→A` (`docs/algorithms/brute-force-tsp.md` §6).
- Cobertura: JaCoCo ya está configurado con `LINE COVEREDRATIO ≥ 0.80`; `mvn verify` lo comprueba sin cambios.

### API (`routelab-api`)

- Tests del `TourMapper` (matriz ↔ `TourInstance`, `TourResult` ↔ DTO).
- Test de integración del endpoint con `RestTestClient`: 200 con tres filas, 200 con una fila `REJECTED`, 400 traducido por `ApiExceptionHandler` para cada código de `TourErrorCode`, 400 `INVALID_REQUEST` para JSON malformado o cuerpo ausente.
- `elapsedMillis`: las tres filas devuelven un número finito `>= 0`; el test no compara su valor exacto.
- Nulos: `destinations: null` y `distances: null` → 400 `INVALID_REQUEST`; `destinations: []` + `distances: [[0]]` → 200 `[depot]`; fila nula → `DISTANCE_MATRIX_SHAPE`; celda nula → `MISSING_DISTANCE`.
- `CA-11` mixto: una fila `SOLVED` y las demás `REJECTED` en la misma respuesta 200; `CA-7`/`RNF-1`: dos peticiones idénticas devuelven la misma ruta y distancia.
- `RNF-4`: petición con distancias decimales → 200, `totalDistance` con decimales y suma de tramos igual (tolerancia `1e-9`), sin truncar a entero.
- `RNF-3`: test de `TourComparisonService` que verifica que las tres estrategias reciben la misma `TourInstance` (con espías o contador) y que la respuesta usa el mismo `depot`.
- En `SOLVED` el JSON no incluye `reason` ni `details`; en `REJECTED` ambos están presentes.
- `RNF-2`: petición real con **10 destinos** (11 nodos). 1 calentamiento + 5 mediciones con `System.nanoTime()`; mediana < 2 s y la fila de fuerza bruta en `SOLVED`. Se mide la respuesta HTTP completa, como se hizo con `RNF-2` en la Fase 1, sin añadir dependencias.

### Frontend (`routelab-web`)

- Vitest + React Testing Library:
  - el editor construye la matriz triangular y la refleja simétrica;
  - la comparación muestra **tres** filas con ruta, distancia y tiempo;
  - la fila rechazada muestra el motivo y no una ruta vacía;
  - un 400 de instancia inválida se muestra en `TourErrorPanel` con `role="alert"`, código, mensaje y `details` (par ofensor), ocultando `ComparisonTable`;
  - un error de red distinto de `ApiRequestError` muestra un mensaje de conexión;
  - editar la instancia limpia el error y los resultados;
  - el panel de tramos suma la distancia total;
  - con la instancia vacía, el botón de comparar está deshabilitado y se indica qué falta.
- `fetch` mockeado con `vi.fn`, sin MSW (mismo criterio que la Fase 1).

### Manual

Guion de la §9 de la spec: instancia vacía → matriz de referencia (80/80/80) → matriz de comparación (21/19) → 11 destinos (una fila rechazada) → solo depósito (`[A]`, 0) → editar una distancia y comprobar el detalle de tramos.

## 6. Riesgos y mitigación

| Riesgo | Mitigación |
|---|---|
| `RNF-2` se acerca al límite con 10 destinos | Medir el test de rendimiento **al principio**; si aprieta, optimizar la generación de permutaciones (`next_permutation` iterativo, sin recursión) y la suma de tramos, sin cambiar el algoritmo ni el límite |
| Empates que rompen el determinismo (`CA-7`) | Desempate explícito en NN, fuerza bruta y 2-opt (`PA-5`), con tests que ejecutan dos veces y comparan ruta y distancia |
| El error de la Fase 1 se repite: heurística y óptimo en sentido inverso parecen un fallo | Documentado en `CA-3` y en `two-opt.md`: mismo ciclo, mismo coste, sentido distinto por el desempate |
| Matriz asimétrica que se cuela en 2-opt | Rechazo al construir la instancia (`ASYMMETRIC_DISTANCE`), antes de llegar al optimizador |
| Payload de `(N+1)²` números | La fase limita la fuerza bruta a 10 destinos; el editor permite el 11.º con un aviso y solo esa fila se rechaza, mientras las heurísticas siguen disponibles |
| Redondeo con distancias decimales | Tolerancia `1e-9` en 2-opt y en la comparación de totales de fuerza bruta; `totalDistance` derivado de `legs` |
| Editor de matrices incómodo de usar | Rejilla triangular editable con el depósito fijado como primera fila y columna |

## 7. Trazabilidad spec → implementación

| Requisito | Dónde se cumple |
|---|---|
| `RF-1` instancia válida y simétrica | `TourInstance` + `TourErrorCode` + `TourErrorPanel` |
| `RF-2` tres estrategias tras `RouteOptimizer` | `tour/` con los tres optimizadores |
| `RF-3` límite de 10 destinos | `BruteForceOptimizer` devuelve `REJECTED` |
| `RF-4` comparador con ruta, distancia y tiempo | `TourComparisonService` + `ComparisonTable` |
| `RF-5` explicabilidad | `TourLeg`, `Tour.totalDistance()` y `TourResult.fromTour` (rechazo por desbordamiento) |
| `RNF-4` decimales, ms y suma | `double` en el motor, `EPS` en fuerza bruta y 2-opt, `TourComparisonService` (ms) y tests de `RNF-4` del §5 |
| `RF-6` crear, editar y comparar desde la interfaz | `TourEditor` + `useCompareTour` |
| `RNF-1` determinismo | Desempate lexicográfico en los tres algoritmos |
| `RNF-2` 10 destinos < 2 s | Test de rendimiento del endpoint |
| `RNF-3` comparación justa | Una instancia compartida, tres llamadas; test de `TourComparisonService` del §5 |
| `RNF-5` cobertura ≥ 80 % | JaCoCo en `mvn verify` |
| `RNF-6` sin solvers externos | Solo JDK en `routing-engine` |

## 8. Cambio en la spec durante la planificación

Al calcular a mano `CA-3` se detectó que la ruta esperada de NN + 2-opt era incorrecta: con el criterio de `PA-5` (mejor mejora por pasada y desempate lexicográfico), el resultado es `A→D→B→C→A` (1+7+9+2 = 19), no `A→C→B→D→A` (2+9+7+1 = 19).

Son el mismo ciclo recorrido en sentido inverso: **la distancia 19 era correcta, la ruta no**. Se aplicó la opción A (corregir la ruta y documentar el empate) en `spec.md` antes de escribir este plan, conforme al principio 8:

- `CA-3` fija ahora `A→D→B→C→A` para la heurística y `A→C→B→D→A` para la fuerza bruta, ambas con 19.
- `PA-5` no cambia.
- El paso 3 de la verificación manual muestra las dos rutas.

En la revisión del plan también se aclaró `CA-9`: una celda `null` en una matriz bien formada es distancia ausente (`MISSING_DISTANCE` con el par ofensor); una fila corta o nula es un error de forma (`DISTANCE_MATRIX_SHAPE` con la fila). Se actualizaron la spec, el modelo y el contrato antes de este plan.

## 9. Fuera de este plan

- `tasks.md` se genera en el siguiente paso (`/tasks 2`).
- No se escribe código de implementación hasta que este plan y los tres documentos de algoritmos estén revisados.
