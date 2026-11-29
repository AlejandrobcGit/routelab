# Spec 001 — RouteLab Graph

**Estado:** Borrador para revisión · **Fase:** 1 · **Depende de:** nada

## 1. Problema

Quiero modelar una red como un grafo, elegir un origen y un destino, y obtener el camino de menor coste entre ambos, viendo visualmente cómo es ese camino.

## 2. Objetivo de aprendizaje

Grafos, vértices, aristas, pesos, listas de adyacencia, Dijkstra, `PriorityQueue`, complejidad computacional y tests unitarios.

## 3. Historias de usuario

- **US-1** Como usuario, quiero crear nodos y conexiones con peso para modelar una red.
- **US-2** Como usuario, quiero seleccionar origen y destino y obtener el camino de menor coste.
- **US-3** Como usuario, quiero ver la ruta resultante resaltada sobre el grafo.
- **US-4** Como usuario, quiero que, si no hay camino o los datos son inválidos, la aplicación me explique el motivo.

## 4. Requisitos funcionales

- **RF-1** Un grafo se compone de nodos con **nombre único** y aristas entre nodos existentes.
- **RF-2** Cada arista tiene un peso **≥ 0**. No se admiten pesos negativos.
- **RF-3** Las aristas son **bidireccionales** en esta fase (grafo no dirigido).
- **RF-4** El resultado de una consulta incluye: secuencia de nodos y coste total.
- **RF-5** Si no existe camino, el resultado lo indica explícitamente con un motivo.
- **RF-6** El usuario puede crear y eliminar nodos y aristas, y editar pesos, desde la interfaz.
- **RF-7** La ruta obtenida se resalta visualmente en el grafo.
- **RF-8** El cálculo lo realiza el backend con una implementación propia de Dijkstra.

## 5. Requisitos no funcionales

- **RNF-1** El motor no depende de Spring (constitución, principio 2).
- **RNF-2** Respuesta en menos de 200 ms para grafos de hasta 1 000 nodos y 5 000 aristas.
- **RNF-3** Resultado determinista ante empates de coste.
- **RNF-4** Cobertura de líneas del motor ≥ 80 %, medida con JaCoCo.

## 6. Criterios de aceptación

Grafo de referencia: `A-B (4)`, `B-D (7)`, `A-C (2)`, `C-D (3)`.

- **CA-1** De A a D devuelve `A → C → D`, coste **5**. (RF-4, RF-8)
- **CA-2** Origen = destino devuelve `[A]`, coste 0.
- **CA-3** Si destino es inalcanzable (nodo aislado) devuelve `NO_PATH` con motivo, sin error 500. (RF-5)
- **CA-4** Una arista con peso negativo se rechaza con un mensaje que indica cuál. (RF-2)
- **CA-5** Un nombre de nodo duplicado se rechaza. (RF-1)
- **CA-6** Una arista hacia un nodo inexistente se rechaza. (RF-1)
- **CA-7** Origen o destino inexistentes devuelven un error claro (400). 
- **CA-8** En la interfaz, tras calcular A→D del grafo de referencia, los nodos A, C, D y las aristas A-C y C-D aparecen resaltados y se muestra "Coste: 5". (US-3)
- **CA-9** Con dos caminos de igual coste, dos ejecuciones sucesivas devuelven el mismo. (RNF-3)

## 7. Casos límite

Grafo vacío · un único nodo · aristas duplicadas (se rechazan con motivo) · bucles A→A (se rechazan con motivo) · peso 0 · pesos decimales · nombres con espacios o vacíos.

## 8. Fuera de alcance

Coordenadas, mapas, depósito, varios destinos, varios vehículos, persistencia en base de datos, autenticación, grafos dirigidos.

## 9. Verificación manual

1. Crear los 4 nodos y las 4 aristas del grafo de referencia.
2. Elegir A → D y calcular. Comprobar ruta y coste (CA-1, CA-8).
3. Añadir un nodo E sin conexiones; calcular A → E. Comprobar mensaje (CA-3).
4. Intentar crear una arista con peso −1. Comprobar rechazo (CA-4).

## 10. Preguntas abiertas

- **PA-1 (cerrada)** Aristas duplicadas entre el mismo par: **se rechazan** con un mensaje que identifica la arista ofensora.
- **PA-2 (cerrada)** Bucles A→A: **se rechazan** con un mensaje que identifica el nodo ofensor.
- **PA-3** ¿Se guarda el grafo entre sesiones? *(propuesta: no; solo en memoria, con exportar/importar JSON opcional)*
- **PA-4** Para fases con red viaria real puede hacer falta grafo dirigido: ¿se prepara el modelo ya? *(propuesta: no; se revisa en Fase 3)*
