---
name: algorithm-doc
description: Plantilla para documentar un algoritmo (Dijkstra, TSP, Nearest Neighbor, 2-opt, Clarke-Wright, CVRP...) antes de implementarlo. Úsala siempre que se vaya a añadir o modificar un algoritmo.
---

Principio de la constitución: **no se implementa un algoritmo que no se comprenda y documente antes.**

Crea `docs/algorithms/<nombre>.md` con exactamente estas secciones:

1. **Idea en una frase**
2. **Qué resuelve y qué no**
3. **Ejemplo resuelto a mano**: paso a paso, con una tabla de estados, sobre un caso de ≤ 5 nodos. Debe poder verificarse con lápiz y papel.
4. **Pseudocódigo**
5. **Complejidad** en tiempo y espacio, con la justificación (no solo la fórmula)
6. **Cuándo falla o da malas soluciones** (contraejemplos)
7. **Tests que lo validan**: tabla de casos con entrada y salida esperada

Modelo de referencia: `docs/algorithms/dijkstra.md`.

No escribas código del algoritmo hasta que este documento exista y el usuario lo haya revisado.
