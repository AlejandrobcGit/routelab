# Spec 007 — RouteLab Cost

**Estado:** Borrador (refinar con `/specify 7`) · **Fase:** 7 · **Depende de:** 006

## 1. Problema
Dejar de asumir que la mejor solución es la de menor distancia. Cada vehículo tiene costes y la función objetivo combina varios factores.

## 2. Objetivo de aprendizaje
Optimización multiobjetivo, función de coste, penalizaciones, ventanas blandas, trade-offs.

## 3. Historias de usuario
- **US-1** Defino `costeKm`, `costeHora` y `costeFijo` por vehículo.
- **US-2** Elijo el objetivo: menor distancia, menor tiempo, menor coste o menos vehículos.
- **US-3** Comparo soluciones alternativas y veo por qué una es mejor económicamente.

## 4. Requisitos funcionales
- **RF-1** `Coste = km × costeKm + horas × costeHora + vehículos × costeFijo + penalizaciones`.
- **RF-2** Penalizaciones configurables: retraso, vehículo adicional, distancia, duración de ruta.
- **RF-3** Selector de objetivo; el motor optimiza según el elegido.
- **RF-4** Desglose del coste por vehículo y por componente (explicabilidad).
- **RF-5** Las ventanas horarias pueden pasar de duras a blandas con penalización.

## 5. Criterios de aceptación

Dos soluciones para el mismo problema:

| | Distancia | Vehículos | Coste |
|---|---|---|---|
| Solución A | 123 km | 3 | 94 € |
| Solución B | 137 km | 2 | 81 € |

- **CA-1** Con objetivo "menor coste", el motor prefiere B aunque tenga más km. (Requiere parámetros de coste definidos en la spec refinada que reproduzcan estas cifras.)
- **CA-2** Con objetivo "menor distancia", prefiere A.
- **CA-3** El desglose suma exactamente el coste total mostrado.
- **CA-4** Con penalización de retraso = 0, una ventana blanda no cambia la solución; con penalización alta, se evita el retraso.
- **CA-5** La UI muestra A y B comparadas y señala la económicamente mejor.

## 6. Fuera de alcance
Facturación real, tarifas de combustible dinámicas.

## 7. Preguntas abiertas
- Valores concretos de costes para el escenario de demostración.
- ¿Multiobjetivo ponderado o frente de Pareto? *(propuesta: ponderado)*
