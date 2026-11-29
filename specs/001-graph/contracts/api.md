# Contrato API — Fase 1

## POST `/api/graph/shortest-path`

### Request
```json
{
  "nodes": ["A", "B", "C", "D"],
  "edges": [
    { "from": "A", "to": "B", "weight": 4 },
    { "from": "B", "to": "D", "weight": 7 },
    { "from": "A", "to": "C", "weight": 2 },
    { "from": "C", "to": "D", "weight": 3 }
  ],
  "origin": "A",
  "destination": "D"
}
```

### 200 — camino encontrado
```json
{ "status": "SOLVED", "path": ["A", "C", "D"], "totalCost": 5 }
```

`reason` se omite en `SOLVED` (es `null` en el motor); en `NO_PATH` es obligatorio y no vacío.

### 200 — sin camino
```json
{
  "status": "NO_PATH",
  "path": [],
  "totalCost": 0,
  "reason": "No existe camino entre A y E: pertenecen a componentes desconectadas."
}
```

### 400 — petición inválida
```json
{
  "error": "NEGATIVE_WEIGHT",
  "message": "La arista A-B tiene peso -3. Los pesos deben ser >= 0.",
  "details": { "from": "A", "to": "B", "weight": -3 }
}
```

### Códigos de error

| Código | Cuándo |
|---|---|
| `NEGATIVE_WEIGHT` | Peso < 0 |
| `INVALID_WEIGHT` | Peso `NaN`/infinito |
| `DUPLICATE_NODE` | Nombre repetido |
| `UNKNOWN_NODE` | Arista, origen o destino referencia un nodo inexistente |
| `DUPLICATE_EDGE` | Arista repetida (PA-1: se rechaza) |
| `SELF_LOOP` | Arista A→A (PA-2: se rechaza) |
| `EMPTY_NODE_NAME` | Nombre vacío, incluidos `origin` o `destination` ausentes |
| `INVALID_REQUEST` | Cuerpo JSON ausente, malformado o `null` (error de forma, no de dominio) |

Los errores de forma de la petición usan `INVALID_REQUEST` con `details: { "field": "body" }`. Los errores de dominio se traducen desde `InvalidGraphException` y conservan sus `details`.

"Sin camino" es un **resultado válido (200)**, no un error.
