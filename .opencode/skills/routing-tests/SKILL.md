---
name: routing-tests
description: Convenciones para escribir y revisar tests de algoritmos y modelos en routing-engine. Úsala al crear o modificar tests del motor.
---

## Principios
- Cada test usa un caso **pequeño con resultado calculado a mano**, explicado en un comentario del propio test.
- Se verifica siempre: **ruta/estructura, coste total y validez** (qué exige el problema: visitar todo, volver al depósito, respetar capacidad/horarios...).
- Tests deterministas: semilla fija si hay aleatoriedad; desempates definidos.

## Casos obligatorios para cualquier algoritmo de rutas
- Grafo/problema vacío
- Un solo nodo o una sola entrega
- Nodos desconectados
- Origen = destino
- Empates de coste (el resultado debe ser determinista)
- Peso/coste 0
- Datos inválidos (el rechazo debe ser explicativo)

## Heurísticas
- En instancias de ≤ 8 nodos se contrastan con fuerza bruta: **la heurística nunca puede ser mejor que el óptimo**.
- Una mejora local (2-opt) nunca empeora la ruta de partida.

## Estilo
- Nombres descriptivos: `shortestPath_returnsDirectRoute_whenOnlyOneEdgeExists`.
- Un concepto por test.
- Grafos de referencia reutilizables en una clase de fixtures (`ReferenceGraphs`).

## Cobertura
Mínimo 80 % en `routing-engine`.
