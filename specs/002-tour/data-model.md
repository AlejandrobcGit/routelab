# Modelo de datos — Fase 2

## Motor (`routing-engine`)

```
TourInstance
├── depot: String                    // no vacío (strip)
├── destinations: List<String>       // orden de la matriz, sin el depósito
├── distances: double[][]            // (N+1)×(N+1), indexada por [depot, ...destinations]
├── names(): List<String>            // [depot, ...destinations]
├── distance(from, to): double
├── destinationCount(): int          // N
└── static fromRows(depot, destinations, rows): TourInstance   // valida y convierte a double[][]

Tour
├── stops: List<String>              // empieza y termina en el depósito
├── legs: List<TourLeg>              // un tramo por par consecutivo
└── totalDistance(): double          // suma de legs; no se almacena

TourLeg
├── from: String
├── to: String
└── distance: double                 // d(from, to)

TourResult
├── strategy: TourStrategy           // BRUTE_FORCE | NEAREST_NEIGHBOR | NEAREST_NEIGHBOR_TWO_OPT
├── status: TourStatus               // SOLVED | REJECTED
├── tour: Tour                       // null si REJECTED
├── reason: String                   // no vacío si REJECTED; null si SOLVED
├── details: Map<String, Object>     // inmutable; vacío si SOLVED
├── totalDistance(): double          // 0 si REJECTED; delega en tour
└── legs(): List<TourLeg>            // vacío si REJECTED; delega en tour
```

`TourResult` **no** contiene el tiempo de ejecución. El cronometraje vive en la API (§3 del plan): el resultado del motor es un valor puro y determinista, que es lo que permite comparar dos ejecuciones (`CA-7`).

El DTO de respuesta omite `reason` y `details` cuando son `null`/vacíos; en `REJECTED` ambos están presentes (contrato §Reglas).

## Interfaces

```
RouteOptimizer
├── strategy(): TourStrategy
└── optimize(TourInstance): TourResult      // nunca lanza excepciones de dominio
```

- La instancia llega **ya validada**; el optimizador puede asumir que es correcta.
- Superar el límite de destinos **no es una excepción**: es un `TourResult` con `status = REJECTED`, para que el comparador pueda mostrar el motivo en la fila de esa estrategia sin abortar las demás (`RF-3`, `PA-4`, `CA-5`).
- Un total no representable tampoco es una excepción: la estrategia afectada devuelve `REJECTED` y las demás siguen ejecutándose (`CA-11`).

## Invariantes

- `names()` = `[depot] + destinations`; todos los nombres se guardan con `strip()`, son únicos y no vacíos. La comparación es exacta, sensible a mayúsculas y conserva los espacios internos.
- El depósito no puede aparecer también como destino.
- `distances` es cuadrada de tamaño `N+1`, con diagonal 0.
- `d(i,j) = d(j,i)` (matriz simétrica).
- Toda distancia es finita y `≥ 0`.
- En un `TourResult` con estado `SOLVED`: `stops[0] == stops[last] == depot`, cada destino aparece exactamente una vez en el interior, y `totalDistance()` es la suma de los tramos.
- Con cero destinos: `stops = [depot]`, `legs = []`, `totalDistance() = 0` (`PA-7`, `CA-10`).
- `SOLVED` ⇔ `tour != null` y `reason == null`; `REJECTED` ⇔ `tour == null` y `reason` no vacío.
- En `SOLVED`, `legs().size() == stops.size() - 1` y `totalDistance() == Σ legs().distance`, y `totalDistance()` es finito; si la suma desborda, el resultado es `REJECTED` (`CA-11`).
- En `REJECTED`, `totalDistance() == 0` y `legs()` vacío.
- `TourResult` no almacena `totalDistance` ni `legs`: los deriva de `tour`, de modo que `CA-8` se cumple por construcción.

## Validación

Se valida al construir la instancia con `TourInstance.fromRows(...)` (fallo rápido con `InvalidTourException`, igual que en la Fase 1). La excepción lleva código estable, motivo legible, elemento ofensor y `details`, que la API reenvía sin parsear textos. La API solo rechaza `destinations`/`distances` nulos como `INVALID_REQUEST` y delega el resto en el motor.

La ausencia de `destinations` o `distances` en el JSON es un error de forma (`INVALID_REQUEST`) que resuelve el mapper; no llega a `TourInstance`.

| Código | Cuándo | `details` |
|---|---|---|
| `EMPTY_DEPOT` | `depot` nulo o vacío tras `strip()` | `{field: "depot"}` |
| `EMPTY_DESTINATION_NAME` | nombre de destino nulo o vacío tras `strip()` | `{index}` |
| `DUPLICATE_NAME` | nombre repetido (tras `strip()`) entre destinos o igual al depósito | `{name}` |
| `DISTANCE_MATRIX_SHAPE` | la matriz no tiene `N+1` filas o alguna fila no tiene `N+1` columnas (incluye fila nula); una fila corta es forma, no celda ausente | `{expected, actual, row?}` |
| `MISSING_DISTANCE` | celda `null` en una matriz con la forma correcta | `{from, to}` |
| `INVALID_DISTANCE` | `NaN` o infinito | `{from, to, distance}` (string) |
| `NEGATIVE_DISTANCE` | distancia < 0 | `{from, to, distance}` |
| `NON_ZERO_DIAGONAL` | `d(x, x) ≠ 0` | `{node, distance}` |
| `ASYMMETRIC_DISTANCE` | `d(i,j) ≠ d(j,i)` | `{from, to, forward, reverse}` |

### Orden de validación

Se aplica en este orden y se informa solo del primer fallo.

| # | Comprobación | Código | `details` |
|---|---|---|---|
| 1 | Cuerpo ausente, `null` o no parseable | `INVALID_REQUEST` | `{field: "body"}` |
| 2 | `destinations` o `distances` ausentes o `null` | `INVALID_REQUEST` | `{field}` |
| 3 | `depot` nulo o vacío tras `strip()` | `EMPTY_DEPOT` | `{field: "depot"}` |
| 4 | Nombre de destino nulo o vacío tras `strip()` | `EMPTY_DESTINATION_NAME` | `{index}` |
| 5 | Nombre repetido o igual al depósito (tras `strip()`) | `DUPLICATE_NAME` | `{name}` |
| 6 | Matriz con distinto número de filas, fila de longitud incorrecta o fila nula | `DISTANCE_MATRIX_SHAPE` | `{expected, actual, row?}` |
| 7 | Celda `null` en una matriz con forma correcta | `MISSING_DISTANCE` | `{from, to}` |
| 8 | `NaN` o infinito | `INVALID_DISTANCE` | `{from, to, distance}` |
| 9 | Distancia negativa | `NEGATIVE_DISTANCE` | `{from, to, distance}` |
| 10 | Diagonal distinta de 0 | `NON_ZERO_DIAGONAL` | `{node, distance}` |
| 11 | Matriz asimétrica | `ASYMMETRIC_DISTANCE` | `{from, to, forward, reverse}` |

Los pasos 1–2 los resuelve el mapper (`INVALID_REQUEST`); los pasos 3–11, `TourInstance.fromRows(...)`.

- **Forma antes que celda**: una fila corta es `DISTANCE_MATRIX_SHAPE`; una celda `null` en una posición válida es `MISSING_DISTANCE`.
- **Nombres antes que matriz**: los nombres definen `N`; validarlos primero evita que un duplicado quede enmascarado por un error de forma.
- **Valor antes que simetría**: negativo y diagonal se comprueban antes que la asimetría, que requiere celdas existentes y válidas.
- `details` de forma: filas incorrectas `{expected: "4x4", actual: "3x4"}`; fila de longitud incorrecta `{expected: "4x4", actual: "4x3", row: 1}`; fila nula `{expected: "4x4", actual: "null", row: 1}` (`row` 0-based).
- `INVALID_DISTANCE` serializa `distance` como string (`"NaN"`, `"Infinity"`), porque `NaN` e infinito no son JSON válido.

### Normalización de nombres

- Se guarda el nombre **ya recortado** con `String.strip()` (Unicode), no `trim()`.
- Vacío = nulo, `""`, `" "` o `"\t"` tras `strip()`.
- Duplicados por comparación exacta sobre el valor recortado, sensible a mayúsculas.
- Se conservan los espacios internos (`"New York"` no cambia) y no se aplica normalización NFC/NFD.
- `tour`, `legs` y `names()` usan los nombres recortados.

## Rechazos que **no** son errores

| Situación | Representación | `details` |
|---|---|---|
| Más de 10 destinos y estrategia de fuerza bruta | `TourResult` con `status = REJECTED` (HTTP 200) | `{destinations: 11, limit: 10}` |
| La suma de los tramos de un recorrido desborda a `Infinity` | `TourResult` con `status = REJECTED` (HTTP 200) | `{total: "Infinity", limit: 1.7976931348623157E308}` |
| Cero destinos | `TourResult` con `status = SOLVED`, `tour = [depot]` | — |

Los dos primeros son resultados esperados del dominio (como «sin camino» en la Fase 1), no entradas inválidas: la instancia es válida y las demás estrategias deben seguir ejecutándose. El motivo del desbordamiento explica que hay que reducir las distancias.
