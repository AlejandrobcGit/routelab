# Algoritmo: Nearest Neighbor (vecino más cercano)

> Documento previo a la implementación (skill `algorithm-doc`). Fase 2.

## 1. Idea en una frase

Desde el nodo actual, ir siempre al destino no visitado más cercano y, cuando no queden, volver al depósito.

## 2. Qué resuelve y qué no

- **Resuelve:** un recorrido cerrado válido (visita todos los destinos y vuelve al depósito) en **O(N²)**, muy rápido incluso con muchos destinos.
- **No resuelve:** no garantiza el óptimo ni tiene cota de error constante. Puede quedar atrapado por una elección local: un vecino muy cercano al principio puede obligar a un salto muy caro al final.
- Es la **ruta de partida** de 2-opt en esta fase.

## 3. Ejemplo resuelto a mano

Matriz de comparación (depósito `A`): `A-B 6`, `A-C 2`, `A-D 1`, `B-C 9`, `B-D 7`, `C-D 5`.

| Paso | Nodo actual | Sin visitar (distancia) | Elegido | Recorrido parcial | Acumulado |
|---|---|---|---|---|---|
| 0 | `A` | `B` (6), `C` (2), `D` (1) | `D` | `A→D` | 1 |
| 1 | `D` | `B` (7), `C` (5) | `C` | `A→D→C` | 6 |
| 2 | `C` | `B` (9) | `B` | `A→D→C→B` | 15 |
| 3 | `B` | — | volver a `A` (6) | `A→D→C→B→A` | **21** |

**Resultado:** `A → D → C → B → A`, distancia **21**.

La distancia óptima de esta misma instancia es **19** (ver `two-opt.md`), así que aquí el algoritmo se queda **2 unidades por encima**, un 10,5 % peor. Sirve como contraejemplo de que «elegir siempre lo más cercano» no es una estrategia óptima.

**Empates:** si dos destinos no visitados están a la misma distancia, se elige el de nombre lexicográficamente menor (`PA-5`). Ver el contraejemplo de §6.

## 4. Pseudocódigo

```
función nearestNeighbor(instancia):
    depot = instancia.depot
    si instancia.destinos está vacía:
        devolver SOLVED([depot], 0)          # sin destinos: [Depot], legs vacíos (CA-10)

    sinVisitar = lista de destinos ordenada con String.compareTo   # orden fijo
    actual     = depot
    ruta       = [depot]
    coste      = 0

    mientras sinVisitar no esté vacía:
        candidato = null
        mejorDist = ∞
        para cada d en sinVisitar (ya ordenada por nombre):  # orden fijo
            si d(actual, d) < mejorDist:                     # estricto: gana el primero = menor nombre
                mejorDist = d(actual, d)
                candidato = d
        ruta.agregar(candidato)
        coste = coste + mejorDist
        actual = candidato
        sinVisitar.quitar(candidato)

    coste = coste + d(actual, depot)
    ruta.agregar(depot)
    devolver SOLVED(ruta, coste)
```

La lista de pendientes se ordena una sola vez con `String.compareTo` (orden natural, sensible a mayúsculas), igual que el modelo. Recorrer una lista ordenada con `<` estricto hace que, en un empate, gane el nombre lexicográficamente menor (`PA-5`). Con cero destinos se devuelve `[depot]` antes del bucle, sin añadir el depósito dos veces.

## 5. Complejidad

- **Tiempo: O(N²)**. Hay `N` pasos (uno por destino) y cada paso recorre los destinos que quedan, que en media son `N/2`; el total es `N + (N-1) + … + 1 = N(N+1)/2`. Ordenar los nombres una vez al principio cuesta `O(N log N)`, despreciable frente al término cuadrático.
- **Espacio: O(N)** para la lista de pendientes y la ruta. La matriz ya existe en la instancia y no se copia.

## 6. Cuándo falla o da malas soluciones

**Contraejemplo 1 — la trampa del vecino cercano.** Depósito `A`, destinos `B`, `C`, `D`:

`A-B 1`, `A-C 2`, `A-D 3`, `B-C 100`, `B-D 100`, `C-D 1`.

- NN: `A→B` (1) → desde `B`, `C` y `D` empatan a 100 → desempate lexicográfico elige `C` (100) → desde `C`, `D` (1) → volver a `A` (3). Total **105**.
- Óptimo: `A→B→D→C→A` = 1 + 100 + 1 + 2 = **104**.

Elegir `B` primero (1, el más cercano) obliga a un salto de 100; nada en el algoritmo mira el coste de salir del nodo elegido.

**Contraejemplo 2 — el ejemplo de §3.** Sin ningún empate, NN da 21 frente al óptimo 19. Basta con que el primer vecino más cercano no pertenezca al ciclo óptimo.

**Contraejemplo 3 — el desempate importa.** Con `A-B 1`, `A-C 1` y el resto igual, la ruta cambia según qué destino se elija; por eso `PA-5` fija el criterio lexicográfico y `CA-7` exige determinismo.

**Cota:** en instancias métricas (triángulo) se sabe que NN no es peor que `O(log N)` veces el óptimo; en el caso general **no hay cota constante**. Por eso esta fase no usa NN como solución final: la usa como entrada de 2-opt y como referencia para comparar.

## 7. Tests que lo validan

| Caso | Entrada | Esperado |
|---|---|---|
| Ejemplo base | Matriz de comparación, depósito `A` | `A→D→C→B→A`, **21** (`CA-3`) |
| Coincide con el óptimo | Matriz de referencia, depósito `A` | `A→B→D→C→A`, **80** (`CA-2`) |
| Distancias decimales | Matriz `1.5/2.25/3.75/0.5/1.25/2.5` | `A→B→C→D→A`, **8.25** (`RNF-4`) |
| Sin destinos | Solo `A` | `[A]`, **0** (`CA-10`) |
| Un destino | `A-B 10` | `A→B→A`, **20** (`CA-10`) |
| Empate de vecinos | `A-B 1`, `A-C 1`, `B-C 5` | Elige `B`; mismo resultado en dos ejecuciones (`PA-5`, `CA-7`) |
| Nunca mejor que el óptimo | Instancias de ≤ 8 nodos | `coste(NN) ≥ coste(óptimo)` siempre |
| Explicabilidad | Cualquier resultado | La suma de tramos es igual a `totalDistance` (`CA-8`) |
