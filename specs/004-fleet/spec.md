# Spec 004 — RouteLab Fleet

**Estado:** Borrador (refinar con `/specify 4`) · **Fase:** 4 · **Depende de:** 003

## 1. Problema
Con varios vehículos y un conjunto de entregas, decidir **qué vehículo realiza cada entrega y en qué orden**. Introduce el **VRP**.

## 2. Objetivo de aprendizaje
VRP, asignación + ordenación, heurísticas de agrupación (p. ej. barrido / asignación por cercanía) combinadas con TSP por ruta.

## 3. Historias de usuario
- **US-1** Defino una flota de N vehículos y un conjunto de entregas.
- **US-2** Obtengo una ruta independiente por vehículo.
- **US-3** Veo cada ruta con un color distinto en el mapa.

## 4. Requisitos funcionales
- **RF-1** Modelo `Vehicle` y `Fleet`; todos los vehículos parten y regresan al mismo depósito.
- **RF-2** Cada entrega se asigna a **exactamente un** vehículo.
- **RF-3** Cada ruta se ordena con los algoritmos de la Fase 2.
- **RF-4** Objetivo: minimizar la suma de distancias de todas las rutas.
- **RF-5** El resultado indica por vehículo: entregas, orden, distancia.

## 5. Criterios de aceptación
- **CA-1** Con 20 entregas y 3 vehículos, cada entrega aparece en una sola ruta y ninguna queda sin asignar.
- **CA-2** Cada ruta comienza y termina en el depósito.
- **CA-3** Un vehículo puede quedar sin ruta si no es necesario (se indica).
- **CA-4** El mapa muestra cada ruta con color distinto y leyenda.
- **CA-5** La suma de distancias del resultado coincide con la suma de las rutas mostradas.
- **CA-6** Con 1 vehículo, el resultado equivale al de la Fase 2.

## 6. Fuera de alcance
Capacidades, horarios, costes por vehículo.

## 7. Preguntas abiertas
- Algoritmo base de reparto (barrido, clustering, Clarke-Wright…) → documento en `docs/algorithms/`.
- ¿Se equilibra la carga de trabajo entre vehículos o solo se minimiza distancia total?
- Número de vehículos: ¿fijo o el motor decide cuántos usar?
