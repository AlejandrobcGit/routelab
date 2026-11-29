# Spec 002 — RouteLab Tour

**Estado:** Borrador (refinar con `/specify 2`) · **Fase:** 2 · **Depende de:** 001

## 1. Problema
Dado un depósito y un conjunto de destinos, calcular un recorrido que parta del depósito, visite todos los destinos **una vez** y regrese al depósito con la menor distancia posible. Introduce el **TSP**.

## 2. Objetivo de aprendizaje
TSP, complejidad factorial, heurísticas constructivas (Nearest Neighbor), mejora local (2-opt), comparación empírica de algoritmos.

## 3. Historias de usuario
- **US-1** Como usuario, defino un depósito y varios destinos con distancias entre ellos.
- **US-2** Como usuario, obtengo un recorrido completo `Depot → … → Depot`.
- **US-3** Como usuario, ejecuto varios algoritmos sobre el mismo problema y comparo distancia y tiempo de ejecución.
- **US-4** Como usuario, observo cómo la fuerza bruta deja de ser viable al crecer el número de destinos.

## 4. Requisitos funcionales
- **RF-1** Se definen un depósito y N destinos; la distancia entre cada par es conocida (matriz o derivada del grafo de la Fase 1 mediante Dijkstra).
- **RF-2** Algoritmos disponibles: Fuerza bruta, Nearest Neighbor, Nearest Neighbor + 2-opt, detrás de una interfaz común `RouteOptimizer`.
- **RF-3** La fuerza bruta se limita a un máximo configurable de destinos (propuesta: 10) y rechaza más con un mensaje explicativo.
- **RF-4** El comparador muestra, por algoritmo: distancia total, tiempo de ejecución y ruta.
- **RF-5** Cada resultado es explicable: orden de visita y distancia de cada tramo.

## 5. Criterios de aceptación

Matriz de referencia (depósito = A): `A-B 10`, `A-C 15`, `A-D 20`, `B-C 35`, `B-D 25`, `C-D 30`.

- **CA-1** Fuerza bruta devuelve distancia **80** (`A→B→D→C→A` o su inverso `A→C→D→B→A`).
- **CA-2** Nearest Neighbor devuelve una ruta válida con distancia ≥ 80.
- **CA-3** NN + 2-opt devuelve distancia ≤ la de NN, nunca menor que la óptima.
- **CA-4** Toda ruta visita cada destino exactamente una vez y empieza y termina en el depósito.
- **CA-5** Con más destinos que el límite, la fuerza bruta devuelve un rechazo explicativo, no se bloquea.
- **CA-6** El comparador muestra una fila por algoritmo ejecutado.

## 6. Fuera de alcance
Mapas, varios vehículos, capacidades, ventanas horarias.

## 7. Preguntas abiertas
- ¿Las distancias se introducen como matriz o se calculan sobre el grafo de la Fase 1?
- ¿Se mide el tiempo con un benchmark simple o con JMH?
- ¿Se fija una semilla para generar problemas aleatorios de prueba?

## 8. Documentos previos requeridos
`docs/algorithms/tsp-brute-force.md`, `nearest-neighbor.md`, `two-opt.md` (skill `algorithm-doc`).
