# Spec 008 — RouteLab Optimizer

**Estado:** Borrador (refinar con `/specify 8`) · **Fase:** 8 · **Depende de:** 007

## 1. Problema
Comparar los algoritmos propios con un **solver especializado** sobre los mismos problemas.

## 2. Objetivo de aprendizaje
Calidad de solución vs tiempo, escalabilidad, optimización combinatoria, integración de un solver detrás de una abstracción.

## 3. Historias de usuario
- **US-1** Ejecuto NN, NN+2-opt y el solver sobre el mismo problema.
- **US-2** Comparo coste y tiempo de ejecución en una tabla.
- **US-3** Observo cómo escala cada estrategia al aumentar entregas y vehículos.

## 4. Requisitos funcionales
- **RF-1** El solver se integra como una implementación más de `RouteOptimizer` (ADR de elección requerido).
- **RF-2** Los algoritmos propios **siguen disponibles** (constitución, principio 3).
- **RF-3** Comparador con coste, tiempo y número de vehículos por algoritmo.
- **RF-4** Límite de tiempo configurable para el solver.
- **RF-5** Generador de problemas de prueba reproducibles (semilla fija).

## 5. Criterios de aceptación

Ejemplo ilustrativo (100 entregas / 10 vehículos):

| Algoritmo | Coste | Tiempo |
|---|---|---|
| Nearest Neighbor | 481 € | 12 ms |
| NN + 2-opt | 423 € | 185 ms |
| Advanced Solver | 389 € | 4,8 s |

- **CA-1** Los tres optimizadores se ejecutan sobre el mismo problema y devuelven soluciones factibles.
- **CA-2** El coste del solver es ≤ al de los algoritmos propios, salvo agotar el tiempo límite (se indica).
- **CA-3** Toda solución devuelta es validada por el mismo verificador de restricciones del motor.
- **CA-4** La tabla del comparador muestra una fila por optimizador y la mejor destacada.

## 6. Fuera de alcance
Infraestructura distribuida para el solver.

## 7. Preguntas abiertas
- Solver a elegir (licencia, integración Java, soporte VRPTW) → ADR-004.
- ¿Cómo se pasa la solución de los algoritmos propios como punto de partida al solver (warm start)?
