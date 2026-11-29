# Algoritmo: Dijkstra

> Documento previo a la implementación (skill `algorithm-doc`). Fase 1.

## 1. Idea en una frase
Expandir siempre el nodo pendiente con menor distancia conocida desde el origen; cuando se expande, esa distancia ya es definitiva.

## 2. Qué resuelve y qué no
- Resuelve: camino de menor coste entre un origen y un destino (o todos) en un grafo con **pesos ≥ 0**.
- No resuelve: pesos negativos (usaría Bellman-Ford), ni visitar varios puntos (eso es TSP/VRP).

## 3. Ejemplo resuelto a mano

Grafo no dirigido: `A-B (4)`, `B-D (7)`, `A-C (2)`, `C-D (3)`. Origen A, destino D.

| Paso | Nodo extraído | dist(A) | dist(B) | dist(C) | dist(D) | Cola |
|---|---|---|---|---|---|---|
| 0 | — | 0 | ∞ | ∞ | ∞ | (A,0) |
| 1 | A (0) | 0 | 4 | 2 | ∞ | (C,2) (B,4) |
| 2 | C (2) | 0 | 4 | 2 | 5 | (B,4) (D,5) |
| 3 | B (4) | 0 | 4 | 2 | 5 | (D,5) (D,11) |
| 4 | D (5) | 0 | 4 | 2 | 5 | (D,11) |

En el paso 3, B ofrece D por 4+7 = 11 > 5, no mejora. Predecesores: `D←C←A`.

**Resultado:** `A → C → D`, coste **5**.

## 4. Pseudocódigo
```
dist[todos] = ∞; dist[origen] = 0; prev[todos] = null
cola = PriorityQueue ordenada por distancia
cola.add((origen, 0))
mientras cola no vacía:
    (u, d) = cola.poll()
    si d > dist[u]: continuar          # entrada obsoleta
    si u == destino: terminar          # parada temprana
    para cada (v, w) en vecinos(u):
        si dist[u] + w < dist[v]:
            dist[v] = dist[u] + w
            prev[v] = u
            cola.add((v, dist[v]))
reconstruir camino siguiendo prev desde destino
```

## 5. Complejidad
- Tiempo: **O((V + E) log V)** con lista de adyacencia y heap binario (cada arista puede insertar una entrada; cada operación del heap cuesta log).
- Espacio: **O(V + E)** para el grafo, O(V) para `dist`/`prev`, hasta O(E) entradas en la cola por la reinserción.

## 6. Cuándo falla
- Pesos negativos: puede dar resultados incorrectos. **RouteLab los rechaza al validar.**
- Nodos desconectados: `dist` queda en ∞ → resultado `NO_PATH`.

## 7. Tests que lo validan
| Caso | Entrada | Esperado |
|---|---|---|
| Ejemplo base | A→D en el grafo anterior | `[A,C,D]`, 5 |
| Origen = destino | A→A | `[A]`, 0 |
| Sin camino | nodo E aislado, A→E | `NO_PATH` |
| Empate de coste | dos caminos de igual coste | cualquiera de los dos, coste igual; resultado determinista |
| Peso 0 | arista con peso 0 | permitida |
| Peso negativo | arista A-B (−3) | rechazo al construir el grafo |
| Grafo lineal | A-B-C-D | camino único |
