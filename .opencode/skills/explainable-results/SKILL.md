---
name: explainable-results
description: Cómo modelar resultados y errores explicables en RouteLab (motor y API). Úsala al diseñar respuestas del motor, validaciones o fallos de restricciones.
---

Principio de la constitución: los resultados deben ser **explicables, no solo correctos**.

## Regla
El motor nunca devuelve solo `boolean` o `null`. Devuelve un resultado con:

- `status`: `SOLVED` | `NO_PATH` | `INFEASIBLE` (según la fase)
- `reason`: texto legible para una persona
- `details`: datos estructurados que justifican el estado

## Qué es error y qué no
- "No hay camino" o "no hay solución factible" son **resultados válidos** (HTTP 200), no excepciones.
- Entrada inválida (peso negativo, nodo inexistente) sí es error de petición (HTTP 400) con un código estable (`NEGATIVE_WEIGHT`).

## Violaciones de restricciones
Se modelan como objetos propios, no cadenas sueltas: `CapacityViolation`, `TimeWindowViolation`...

## Ejemplo (capacidad)
```
status: INFEASIBLE
reason: El vehículo V2 excede su capacidad en 70 kg.
details: { vehicle: V2, capacity: 500, assigned: [A:260, B:310], total: 570, excess: 70 }
```

## Ejemplo (horario)
```
status: INFEASIBLE
reason: Llegada a A a las 12:14, la ventana cierra a las 12:00.
details: { stop: A, arrival: 12:14, windowEnd: 12:00, delayMinutes: 14 }
```

## Comprobación
Antes de dar por buena una funcionalidad de motor, pregúntate: *¿una persona que ve este fallo sabe qué cambiar?*
