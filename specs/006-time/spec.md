# Spec 006 — RouteLab Time

**Estado:** Borrador (refinar con `/specify 6`) · **Fase:** 6 · **Depende de:** 005

## 1. Problema
Incorporar **ventanas horarias** y **tiempos de servicio**. Las rutas deben cumplir capacidad y horarios. Introduce el **VRPTW**.

## 2. Objetivo de aprendizaje
Simulación temporal de rutas, espera, retraso, factibilidad temporal.

## 3. Historias de usuario
- **US-1** Defino ventana horaria y tiempo de descarga por entrega.
- **US-2** Obtengo rutas con horas de llegada, espera y salida por parada.
- **US-3** Entiendo por qué una ruta es inviable por horario.

## 4. Requisitos funcionales
- **RF-1** `Delivery.timeWindow` (inicio, fin) y `Delivery.serviceTime`.
- **RF-2** Motor temporal: desplazamiento, llegada, espera, servicio, salida, retraso.
- **RF-3** Si se llega antes de abrir la ventana, el vehículo **espera**.
- **RF-4** Llegar después del cierre es una violación (restricción dura en esta fase).
- **RF-5** Se necesita velocidad media o tiempos de viaje entre pares (decisión abierta).

## 5. Criterios de aceptación

Ejemplo de simulación (salida 08:00; tiempo de viaje depósito→B = 37 min; B→A = 37 min; servicio = 20 min; ventana B 08:30–10:30; ventana A 10:00–12:00):

```
08:00 sale del depósito
08:37 llega a B (dentro de ventana)
08:57 sale de B (20 min de servicio)
09:34 llega a A (ventana abre a las 10:00)
10:00 espera 26 min, comienza servicio
10:20 sale de A
```

- **CA-1** El motor reproduce exactamente la secuencia anterior.
- **CA-2** Llegada tras el cierre de la ventana ⇒ ruta `INFEASIBLE` con parada, hora de llegada y hora de cierre.
- **CA-3** Ninguna ruta del resultado viola capacidad ni ventanas.
- **CA-4** La UI muestra el cronograma por parada.
- **CA-5** El tiempo de espera se contabiliza en la duración total de la ruta.

## 6. Fuera de alcance
Ventanas blandas con penalización (Fase 7), jornada máxima del conductor (futuro).

## 7. Preguntas abiertas
- Origen de los tiempos de viaje: servicio externo vs velocidad media sobre distancia.
- Hora de salida del depósito: ¿fija o decidida por el motor?
- ¿Se permite esperar sin límite?
