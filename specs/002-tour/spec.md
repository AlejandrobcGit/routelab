# Spec 002 — RouteLab Tour

**Estado:** Completada · **Fase:** 2 · **Depende de:** 001

## 1. Problema

Dado un depósito y un conjunto de destinos con distancias conocidas entre cada par, calcular un recorrido que parta del depósito, visite todos los destinos una vez y regrese al depósito con la menor distancia posible. Introduce el TSP y permite comparar estrategias exactas y heurísticas sobre la misma instancia.

## 2. Objetivo de aprendizaje

TSP, complejidad factorial, heurísticas constructivas (Nearest Neighbor), mejora local (2-opt), comparación empírica de algoritmos, determinismo y resultados explicables.

## 3. Historias de usuario

- **US-1** Como usuario, defino un depósito, varios destinos y las distancias entre cada par.
- **US-2** Como usuario, obtengo un recorrido completo `Depot → … → Depot` con su distancia.
- **US-3** Como usuario, ejecuto varios algoritmos sobre la misma instancia y comparo ruta, distancia y tiempo de ejecución.
- **US-4** Como usuario, compruebo cómo la fuerza bruta deja de ser viable al crecer el número de destinos.

## 4. Requisitos funcionales

- **RF-1** La instancia tiene un depósito y N destinos con nombre único. La distancia entre cada par es conocida, finita y ≥ 0.
- **RF-2** Se ofrecen tres estrategias —fuerza bruta (óptima), Nearest Neighbor y Nearest Neighbor + 2-opt— que implementan el contrato común `RouteOptimizer` definido en `data-model.md` §Interfaces, para que el comparador las trate de forma uniforme.
- **RF-3** La fuerza bruta se limita a 10 destinos; con más, se rechaza con un mensaje que explica el límite.
- **RF-4** El comparador muestra, por estrategia: ruta, distancia total y tiempo de ejecución.
- **RF-5** Cada resultado es explicable: tramos en orden con su distancia, y la suma coincide con la distancia total.
- **RF-6** El usuario puede crear y editar la instancia y lanzar la comparación desde la interfaz.

## 5. Requisitos no funcionales

- **RNF-1** Determinismo: misma instancia y misma estrategia producen siempre la misma ruta y la misma distancia; los empates se resuelven con un criterio fijo.
- **RNF-2** La fuerza bruta con 10 destinos responde en menos de 2 s en el entorno de desarrollo; por encima del límite se rechaza de inmediato.
- **RNF-3** Comparación justa: todas las estrategias se ejecutan sobre la misma instancia y se reportan distancia y tiempo de cada una.
- **RNF-4** Explicabilidad y precisión: se admiten distancias decimales; el tiempo se informa en milisegundos y la suma de tramos coincide con el total.
- **RNF-5** Cobertura de líneas del motor ≥ 80 %.
- **RNF-6** El motor no incorpora solvers externos (constitución, principio 3).

## 6. Criterios de aceptación

Matriz de referencia (depósito = A): `A-B 10`, `A-C 15`, `A-D 20`, `B-C 35`, `B-D 25`, `C-D 30`.

- **CA-1** Fuerza bruta devuelve distancia **80** en `A→B→D→C→A` (10+25+30+15); el desempate lexicográfico descarta el inverso `A→C→D→B→A`. (RF-1, RF-2; US-2)
- **CA-2** Nearest Neighbor devuelve una ruta válida en la matriz de referencia; su valor es **80** (`A→B→D→C→A`) y nunca es menor que el óptimo. (RF-2; US-2)
- **CA-3** Con la matriz de comparación `A-B 6`, `A-C 2`, `A-D 1`, `B-C 9`, `B-D 7`, `C-D 5`: NN devuelve **21** (`A→D→C→B→A`, 1+5+9+6); NN + 2-opt baja a **19** (`A→D→B→C→A`, 1+7+9+2), igual al óptimo y nunca por debajo. La fuerza bruta devuelve también **19**, en `A→C→B→D→A` (2+9+7+1), que es la ruta óptima lexicográficamente menor; la heurística llega al mismo coste recorriendo el ciclo en sentido inverso. (RF-1, RF-2; US-3)
- **CA-4** Toda ruta devuelta empieza y termina en el depósito y visita cada destino exactamente una vez. (RF-1; US-2)
- **CA-5** Con 11 destinos, la fuerza bruta se rechaza con un mensaje que indica el límite y no bloquea la aplicación; las heurísticas siguen disponibles. (RF-3; US-4)
- **CA-6** El comparador muestra una fila por cada una de las tres estrategias, con ruta, distancia y tiempo, o el motivo del rechazo si la estrategia no produce resultado. (RF-4; US-3)
- **CA-7** Dos ejecuciones sucesivas de la misma estrategia sobre la misma instancia devuelven la misma ruta y la misma distancia. (RNF-1; US-3)
- **CA-8** El detalle de una ruta muestra la distancia de cada tramo y su suma es igual a la distancia total. (RF-5; US-2)
- **CA-9** Una distancia negativa, una celda de distancia ausente (`null` en una matriz bien formada) o una matriz asimétrica se rechaza con un mensaje que identifica el par ofensor; una fila corta o nula se rechaza como error de forma (`DISTANCE_MATRIX_SHAPE`) identificando la fila. (RF-1)
- **CA-10** Sin destinos se devuelve `[Depot]` con distancia 0; con un destino, la ruta es `Depot→X→Depot` con distancia `2 × d(Depot,X)`. (RF-1; US-2)
- **CA-11** Si la suma de los tramos de un recorrido no es representable como `double` finito (desbordamiento a `Infinity`), la estrategia afectada devuelve `REJECTED` con un motivo legible y `details` con el total y el límite; las demás filas siguen disponibles y la API responde `200`, nunca un `500` ni un `Infinity` serializado. (RF-5, RNF-4)

## 7. Casos límite

Instancia vacía (sin depósito) · sin destinos · un destino · dos destinos · empates de distancia · distancias decimales · distancia 0 · matriz incompleta · matriz asimétrica · distancia negativa o no finita · suma de distancias que desborda a `Infinity` · nombre de destino repetido o igual al depósito · 10 frente a 11 destinos · nombres con espacios o vacíos.

## 8. Fuera de alcance

Mapas, varios vehículos, capacidades, ventanas horarias, matrices asimétricas, distancias reales por carretera, generación aleatoria de instancias y solvers externos (hasta la fase 8).

## 9. Verificación manual

1. Con la instancia vacía, comprobar que la comparación está deshabilitada y que se indica qué falta.
2. Introducir la matriz de referencia y ejecutar las tres estrategias: comprobar 80/80/80 y tres filas en el comparador.
3. Introducir la matriz de comparación: comprobar NN **21** (`A→D→C→B→A`) y NN + 2-opt **19** (`A→D→B→C→A`).
4. Introducir una instancia con 11 destinos: la fuerza bruta se rechaza con mensaje en su fila y las heurísticas responden.
5. Dejar solo el depósito: comprobar `[Depot]` con distancia 0 y el mensaje «sin destinos».
6. Editar una distancia y comprobar que los resultados y el detalle de tramos cambian de forma coherente.

## 10. Preguntas abiertas

- **PA-1 (cerrada)** Las distancias se introducen como matriz explícita; no se derivan del grafo de la Fase 1. La instancia arranca vacía y el usuario introduce depósito, destinos y distancias.
- **PA-2 (cerrada)** Solo se admiten matrices simétricas. Una matriz asimétrica se rechaza con un mensaje que identifica el par ofensor, porque 2-opt y el modelo de esta fase asumen simetría.
- **PA-3 (cerrada)** El límite de la fuerza bruta es fijo: 10 destinos; no es configurable en esta fase.
- **PA-4 (cerrada)** El comparador ejecuta siempre las tres estrategias. Si hay más de 10 destinos, la fuerza bruta termina en rechazo explicativo y las dos heurísticas devuelven su resultado; el comparador muestra el motivo en la fila rechazada.
- **PA-5 (cerrada)** Los empates se resuelven por orden lexicográfico del nombre de nodo: en Nearest Neighbor se elige el destino menor entre los equidistantes; en fuerza bruta se devuelve la ruta óptima lexicográficamente menor; en 2-opt se aplica, entre mejoras empatadas, la que produce la ruta lexicográficamente menor, hasta que ninguna mejore.
- **PA-6 (cerrada)** No se generan instancias aleatorias en esta fase: las aporta el usuario y los tests usan matrices fijas. El tiempo se mide con reloj de pared alrededor de cada algoritmo, en milisegundos, como dato orientativo, sin JMH. El test de rendimiento puede usar calentamiento y mediana, como RNF-2 en la Fase 1.
- **PA-7 (cerrada)** Un recorrido con depósito y cero destinos es válido: `[Depot]` con distancia 0. Las tres estrategias devuelven ese resultado y el comparador lo explica como «sin destinos». Una instancia sin depósito no se ejecuta.
