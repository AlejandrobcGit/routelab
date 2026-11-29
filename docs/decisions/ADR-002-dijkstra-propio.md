# ADR-002 — Implementación propia de Dijkstra

**Estado:** Aceptada

## Contexto
El objetivo de la Fase 1 es comprender grafos y caminos mínimos, no obtener el resultado con la mínima fricción.

## Opciones consideradas
1. Librería de grafos (JGraphT).
2. Implementación propia con lista de adyacencia y `PriorityQueue`.

## Decisión
Opción 2. Sin librerías de grafos hasta la Fase 8.

## Consecuencias
- (+) Se entiende el algoritmo y su complejidad O((V+E) log V).
- (+) Las implementaciones propias pueden compararse después con el solver.
- (−) Más código y más tests que mantener.
- Java no ofrece *decrease-key* en `PriorityQueue`: se usa reinserción y se descartan entradas obsoletas.
