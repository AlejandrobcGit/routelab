# Contrato API — Fase 2

## POST `/api/tour/compare`

Ejecuta **siempre las tres estrategias** sobre la misma instancia y devuelve una fila por estrategia (`PA-4`, `CA-6`).

### Request

`distances` es una matriz cuadrada de tamaño `(N+1)×(N+1)`, donde las filas y columnas siguen el orden `[depot, ...destinations]`. Una celda puede llegar como `null`; si la forma de la matriz es correcta, el motor la trata como ausente y responde `MISSING_DISTANCE` con `details {from, to}` (una fila corta o nula es `DISTANCE_MATRIX_SHAPE`).

```json
{
  "depot": "A",
  "destinations": ["B", "C", "D"],
  "distances": [
    [0,  10, 15, 20],
    [10, 0,  35, 25],
    [15, 35, 0,  30],
    [20, 25, 30, 0 ]
  ]
}
```

### 200 — comparación de la matriz de referencia

```json
{
  "depot": "A",
  "results": [
    {
      "strategy": "BRUTE_FORCE",
      "status": "SOLVED",
      "tour": ["A", "B", "D", "C", "A"],
      "totalDistance": 80,
      "elapsedMillis": 0.4,
      "legs": [
        { "from": "A", "to": "B", "distance": 10 },
        { "from": "B", "to": "D", "distance": 25 },
        { "from": "D", "to": "C", "distance": 30 },
        { "from": "C", "to": "A", "distance": 15 }
      ]
    },
    {
      "strategy": "NEAREST_NEIGHBOR",
      "status": "SOLVED",
      "tour": ["A", "B", "D", "C", "A"],
      "totalDistance": 80,
      "elapsedMillis": 0.03,
      "legs": [ "...misma forma..." ]
    },
    {
      "strategy": "NEAREST_NEIGHBOR_TWO_OPT",
      "status": "SOLVED",
      "tour": ["A", "B", "D", "C", "A"],
      "totalDistance": 80,
      "elapsedMillis": 0.05,
      "legs": [ "...misma forma..." ]
    }
  ]
}
```

`elapsedMillis` es **orientativo** (`PA-6`). Se mide con `System.nanoTime()` alrededor de cada `optimize`, como `(fin - inicio) / 1_000_000.0`, y se redondea a **3 decimales** (microsegundos). Es un `double >= 0`; puede valer `0.0` en llamadas inmediatas (por ejemplo, la fila rechazada). No decide qué ruta es mejor y no se usa para comparar estrategias entre sí en términos de calidad.

### 200 — una estrategia rechazada (más de 10 destinos)

La petición es válida: la instancia con 11 destinos se acepta y las heurísticas devuelven resultado. Solo la fuerza bruta se rechaza, **en su propia fila**.

```json
{
  "strategy": "BRUTE_FORCE",
  "status": "REJECTED",
  "tour": null,
  "totalDistance": 0,
  "elapsedMillis": 0,
  "legs": [],
  "reason": "La fuerza bruta admite como máximo 10 destinos; la instancia tiene 11.",
  "details": { "destinations": 11, "limit": 10 }
}
```

### 200 — una estrategia rechazada por desbordamiento

La instancia es válida (todas las celdas son finitas), pero la suma de los tramos de un recorrido desborda a `Infinity`. La fila afectada se rechaza; **nunca** se serializa un `double` no finito ni se devuelve un `500`.

```json
{
  "strategy": "NEAREST_NEIGHBOR",
  "status": "REJECTED",
  "tour": null,
  "totalDistance": 0,
  "elapsedMillis": 0.03,
  "legs": [],
  "reason": "La distancia total del recorrido no es representable como número finito; reduce las distancias.",
  "details": { "total": "Infinity", "limit": 1.7976931348623157E308 }
}
```

`total` se serializa como string porque `Infinity` no es JSON válido; `limit` es `Double.MAX_VALUE`.

### 200 — sin destinos

```json
{
  "depot": "A",
  "results": [
    {
      "strategy": "BRUTE_FORCE",
      "status": "SOLVED",
      "tour": ["A"],
      "totalDistance": 0,
      "elapsedMillis": 0.01,
      "legs": []
    }
  ]
}
```

Las tres filas tienen la misma forma; se muestran tres por brevedad. `CA-10` y `PA-7` fijan este comportamiento y la interfaz lo explica como «sin destinos».

### 400 — instancia inválida

```json
{
  "error": "ASYMMETRIC_DISTANCE",
  "message": "La distancia A-B es 10, pero B-A es 12. La matriz debe ser simétrica.",
  "details": { "from": "A", "to": "B", "forward": 10, "reverse": 12 }
}
```

### Códigos de error

| Código | Cuándo |
|---|---|
| `EMPTY_DEPOT` | `depot` ausente o vacío tras `strip()` |
| `EMPTY_DESTINATION_NAME` | nombre de destino vacío tras `strip()` |
| `DUPLICATE_NAME` | nombre repetido tras `strip()`, incluido el depósito usado como destino |
| `DISTANCE_MATRIX_SHAPE` | la matriz no tiene `(N+1)×(N+1)` filas/columnas o alguna fila es nula; una fila corta es forma, no celda ausente |
| `MISSING_DISTANCE` | celda `null` en una matriz con la forma correcta |
| `INVALID_DISTANCE` | `NaN` o infinito (el `details.distance` se serializa como string) |
| `NEGATIVE_DISTANCE` | distancia < 0 |
| `NON_ZERO_DIAGONAL` | la diagonal no es 0 |
| `ASYMMETRIC_DISTANCE` | `d(i,j) ≠ d(j,i)` |
| `INVALID_REQUEST` | cuerpo JSON ausente, malformado o `null`, o `destinations`/`distances` ausentes o `null` (error de forma, no de dominio) |

Los errores de dominio se traducen desde `InvalidTourException` y conservan sus `details`; `INVALID_REQUEST` se genera en la API para problemas de forma, igual que en la Fase 1.

## Reglas del contrato

- `results` contiene siempre **tres** elementos, en el orden `BRUTE_FORCE`, `NEAREST_NEIGHBOR`, `NEAREST_NEIGHBOR_TWO_OPT`.
- `status` es `SOLVED` o `REJECTED`; no hay un tercer estado en esta fase.
- En `SOLVED`, `tour` empieza y termina en `depot` y la suma de `legs[].distance` coincide con `totalDistance` (`CA-8`).
- La misma petición repetida devuelve la misma `tour` y el mismo `totalDistance` (`CA-7`). `elapsedMillis` puede variar.
- `totalDistance` y `legs` se derivan de `Tour`; en `REJECTED` valen `0` y `[]`.
- En `SOLVED` se omiten `reason` y `details`; en `REJECTED` ambos están presentes, con `details` como datos del rechazo.
- Si la suma de tramos de una estrategia no es finita, esa fila es `REJECTED` (HTTP 200) con `details {total, limit}`; no se serializa `Infinity` ni se responde `500` (`CA-11`).
- `destinations: []` es válido (sin destinos); `destinations: null` y `distances: null` se rechazan como `INVALID_REQUEST` con `details {field}`.
- Se informa del primer error en este orden: campos nulos (`INVALID_REQUEST`) → `EMPTY_DEPOT` → nombres (`EMPTY_DESTINATION_NAME`, `DUPLICATE_NAME`) → `DISTANCE_MATRIX_SHAPE` → `MISSING_DISTANCE` → `INVALID_DISTANCE` → `NEGATIVE_DISTANCE` → `NON_ZERO_DIAGONAL` → `ASYMMETRIC_DISTANCE`.
- Los nombres se guardan con `strip()`; los duplicados se comparan de forma exacta, sensible a mayúsculas y conservando los espacios internos.
- No hay estado en el servidor: cada petición lleva la instancia completa (principio 6 de la constitución).
