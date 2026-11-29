# Spec 005 — RouteLab Capacity

**Estado:** Borrador (refinar con `/specify 5`) · **Fase:** 5 · **Depende de:** 004

## 1. Problema
Incorporar **capacidad** a los vehículos: ninguna ruta puede superar la capacidad de su vehículo. Introduce el **CVRP**.

## 2. Objetivo de aprendizaje
Restricciones duras, factibilidad, modelado de violaciones, explicabilidad de fallos.

## 3. Historias de usuario
- **US-1** Defino capacidad (kg) por vehículo y peso por entrega.
- **US-2** Obtengo rutas que respetan la capacidad.
- **US-3** Si no hay solución, entiendo **por qué** y qué ajustar.

## 4. Requisitos funcionales
- **RF-1** `Vehicle.capacity` y `Delivery.weight` (kg). Volumen queda para una iteración posterior.
- **RF-2** Invariante: `cargaRuta <= capacidadVehículo` para toda ruta.
- **RF-3** Un pedido individual que excede la capacidad de **todos** los vehículos se detecta antes de optimizar.
- **RF-4** Resultado `INFEASIBLE` con detalle estructurado (skill `explainable-results`).

## 5. Criterios de aceptación
- **CA-1** Vehículo de 500 kg y entregas A=120, B=260, C=190 (total 570): no pueden ir en una sola ruta; con dos vehículos se obtiene una asignación factible.
- **CA-2** Ninguna ruta del resultado supera su capacidad.
- **CA-3** Un pedido de 600 kg con vehículos de 500 kg devuelve `INFEASIBLE` indicando el pedido y la capacidad máxima.
- **CA-4** Mensaje de ejemplo:
  ```
  No se ha encontrado una solución válida.
  Vehículo V2 · Capacidad: 500 kg
  A 260 kg + B 310 kg = 570 kg · Exceso: 70 kg
  ```
- **CA-5** La UI muestra la carga de cada ruta frente a su capacidad.

## 6. Fuera de alcance
Volumen, múltiples compartimentos, ventanas horarias.

## 7. Preguntas abiertas
- Estrategia ante infactibilidad: ¿solo informar o sugerir (añadir vehículo, dividir pedido)?
- ¿Se permite fraccionar un pedido entre vehículos? *(propuesta: no)*
