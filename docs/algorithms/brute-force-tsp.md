# Algoritmo: Fuerza bruta para TSP

> Documento previo a la implementación (skill `algorithm-doc`). Fase 2.

## 1. Idea en una frase

Enumerar todos los recorridos cerrados posibles desde el depósito y quedarse con el de menor distancia; es la referencia exacta contra la que se miden las heurísticas.

## 2. Qué resuelve y qué no

- **Resuelve:** el recorrido de menor coste que parte del depósito, visita cada destino exactamente una vez y vuelve al depósito, en una instancia con matriz de distancias completa y simétrica.
- **No resuelve:** instancias grandes (el coste crece factorialmente), varios vehículos, capacidad o ventanas horarias. Tampoco sirve con distancias desconocidas o negativas: esas entradas se rechazan al construir la instancia. En esta fase tampoco se usa con matrices asimétricas, aunque el algoritmo podría resolverlas: 2-opt no las admite y la instancia las rechaza antes (`PA-2`, `CA-9`).
- **Límite de la fase:** se ejecuta hasta **10 destinos**. Con 11 o más devuelve un rechazo explicativo en lugar de un resultado (`RF-3`).

## 3. Ejemplo resuelto a mano

Matriz de referencia (depósito `A`): `A-B 10`, `A-C 15`, `A-D 20`, `B-C 35`, `B-D 25`, `C-D 30`.

Hay 3 destinos, así que se enumeran **3! = 6** ordenaciones, siempre empezando y terminando en `A`.

| # | Recorrido | Cálculo | Total | Mejor hasta ahora |
|---|---|---|---|---|
| 1 | `A→B→C→D→A` | 10 + 35 + 30 + 20 | 95 | 95 |
| 2 | `A→B→D→C→A` | 10 + 25 + 30 + 15 | **80** | **80** |
| 3 | `A→C→B→D→A` | 15 + 35 + 25 + 20 | 95 | 80 |
| 4 | `A→C→D→B→A` | 15 + 30 + 25 + 10 | **80** | 80 (no mejora: 80 no es menor que 80) |
| 5 | `A→D→B→C→A` | 20 + 25 + 35 + 15 | 95 | 80 |
| 6 | `A→D→C→B→A` | 20 + 30 + 35 + 10 | 95 | 80 |

**Resultado:** `A → B → D → C → A`, distancia **80**.

La fila 4 empata con la 2: es el mismo ciclo recorrido al revés. Como solo se acepta una mejora **estricta con tolerancia `EPS = 1e-9`**, el primer óptimo encontrado se conserva y el desempate queda resuelto sin código extra: enumerando en orden lexicográfico garantizado por `next_permutation`, el primero es también el lexicográficamente menor (`PA-5`, `CA-1`). La tolerancia evita que, con distancias decimales, el inverso gane por una diferencia de redondeo de último bit. Con 3 destinos el primer óptimo coincide por casualidad; el orden de Heap no es lexicográfico y con 4 o más deja de coincidir (ver §6).

## 4. Pseudocódigo

```
constante EPS = 1e-9        # las distancias son double

función bruteForce(instancia):
    si instancia.destinos.size() > 10:
        devolver REJECTED(destinos, limite = 10)

    depot = instancia.depot
    si instancia.destinos está vacía:
        devolver SOLVED([depot], 0)          # sin destinos: [Depot], legs vacíos (CA-10)

    destinos = ordenar con String.compareTo(instancia.destinos)   # orden lexicográfico
    mejorRuta  = null
    mejorCoste = ∞

    para cada permutación p de destinos en orden lexicográfico:
        ruta  = [depot] + p + [depot]
        coste = suma de d(ruta[i], ruta[i+1]) para i = 0 .. |p|
        si coste < mejorCoste - EPS:           # estricto con tolerancia: conserva el primero en los empates
            mejorCoste = coste
            mejorRuta  = ruta

    devolver SOLVED(mejorRuta, mejorCoste)
```

Implementación prevista: permutaciones generadas con **`next_permutation`** sobre la lista de destinos ya ordenada. La primera permutación es la identidad y cada llamada produce la siguiente en orden lexicográfico, sin recursión ni memoria extra. No se usa **Heap**: su orden de generación no es lexicográfico y no garantiza que el primer óptimo sea el lexicográficamente menor.

La comparación de totales usa `EPS = 1e-9` porque las distancias son `double`: dos rutas que son el mismo ciclo en sentido inverso suman las mismas aristas en distinto orden y pueden diferir en el último bit. Con la tolerancia, la primera ruta (la lexicográficamente menor) se conserva también con decimales. En los ejemplos con enteros el comportamiento es idéntico al de una comparación estricta.

La lista de destinos se ordena con `String.compareTo` (orden natural, sensible a mayúsculas), no con un `Collator` dependiente de la configuración regional. Así el orden coincide con la comparación de nombres del modelo y el resultado es determinista.

## 5. Complejidad

- **Tiempo: O(N! · N)**, con `N` = número de destinos. Hay `N!` ordenaciones (el depósito va fijo en primera posición) y cada una se evalúa sumando `N + 1` tramos. Con `N = 10`: 3 628 800 recorridos × 11 tramos ≈ 40 millones de sumas, holgado dentro del presupuesto de `RNF-2` (< 2 s), pero con `N = 12` ya son 479 millones de recorridos y deja de ser viable.
- **Espacio: O(N)** para la permutación actual y la mejor ruta guardada; el algoritmo iterativo no usa pila de recursión.

## 6. Cuándo falla o da malas soluciones

- **Nunca da una solución peor que el óptimo**: es el óptimo por definición. El riesgo es el contrario, **no terminar**.
- **Crecimiento factorial.** Cada destino adicional multiplica el tiempo por el nuevo número de destinos (`N+1` si antes había `N`):

  | Destinos | Recorridos (`N!`) | Tramos evaluados (`N!·(N+1)`) |
  |---|---|---|
  | 5 | 120 | 720 |
  | 8 | 40 320 | 362 880 |
  | 10 | 3 628 800 | 39 916 800 |
  | 12 | 479 001 600 | 6 227 020 800 |

  Por eso esta fase fija el límite en 10 (`RF-3`, `PA-3`).
- **Matriz asimétrica:** el recorrido inverso deja de costar lo mismo. El algoritmo seguiría funcionando, pero las heurísticas de la fase (2-opt) no; por eso la instancia rechaza matrices asimétricas antes de llegar aquí (`CA-9`).
- **Empates:** si se comparase con `<=` en lugar de `< - EPS`, se conservaría el último óptimo en lugar del primero. Con `next_permutation` eso devolvería la ruta lexicográficamente **mayor** y rompería `PA-5`/`CA-1` (aunque el resultado seguiría siendo determinista). La tolerancia `EPS` es la que hace robusta la comparación con decimales; sin ella, el inverso podría ganar por redondeo.
- **Orden de enumeración:** Heap no enumera en orden lexicográfico. Contraejemplo con depósito `A` y destinos `B, C, D, E` (`A-B 12`, `A-C 2`, `A-D 20`, `A-E 8`, `B-C 4`, `B-D 13`, `B-E 6`, `C-D 1`, `C-E 20`, `D-E 9`): el óptimo vale **30**, la ruta lexicográficamente menor es `A→B→E→D→C→A` (`BEDC`), pero Heap encuentra antes `A→C→D→B→E→A` (`CDBE`), también con 30. Usar `next_permutation` evita depender del orden.

## 7. Tests que lo validan

| Caso | Entrada | Esperado |
|---|---|---|
| Ejemplo base | Matriz de referencia, depósito `A` | `A→B→D→C→A`, **80** |
| Desempate lexicográfico | Matriz de comparación (ver §3 de `two-opt.md`) | `A→C→B→D→A`, **19**, no su inverso |
| Desempate con 4 destinos | Contraejemplo de §6 (depósito `A`, destinos `B, C, D, E`) | `A→B→E→D→C→A`, **30**, no `A→C→D→B→E→A` |
| Sin destinos | Solo `A` | `[A]`, **0** (`CA-10`) |
| Un destino | `A-B 10` | `A→B→A`, **20** (`CA-10`) |
| Dos destinos | `A-B 1`, `A-C 5`, `B-C 2` | `A→B→C→A`, **8** |
| Distancias decimales | Matriz `1.5/2.25/3.75/0.5/1.25/2.5` | `A→B→D→C→A`, **7.5**; el inverso no gana por redondeo (`RNF-4`) |
| Límite alcanzado | 10 destinos | `SOLVED` |
| Límite superado | 11 destinos | `REJECTED` con `details {destinations: 11, limit: 10}` y motivo legible (`CA-5`) |
| Determinismo | Misma instancia, dos ejecuciones | Misma ruta y misma distancia (`CA-7`) |
| Explicabilidad | Cualquier resultado `SOLVED` | La suma de los tramos es igual a `totalDistance` (`CA-8`) |
