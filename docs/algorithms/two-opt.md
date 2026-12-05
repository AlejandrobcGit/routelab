# Algoritmo: 2-opt

> Documento previo a la implementación (skill `algorithm-doc`). Fase 2.

## 1. Idea en una frase

Mejorar una ruta ya construida invirtiendo el orden de un tramo interior: si el cambio acorta el recorrido, se aplica, y se repite hasta que ninguna inversión mejore.

## 2. Qué resuelve y qué no

- **Resuelve:** mejorar localmente cualquier recorrido cerrado válido. En matrices **simétricas**, invertir un tramo solo cambia dos aristas, así que cada movimiento se evalúa en **O(1)** para calcular `δ`; una pasada cuesta **O(N²)** para `δ` y puede llegar a **O(N³)** si el desempate lexicográfico compara muchas rutas candidatas (ver §5).
- **No resuelve:** no garantiza el óptimo global. Se detiene en el primer **óptimo local**, que puede estar por encima del óptimo real (§6).
- **No es válido con matrices asimétricas:** al invertir un tramo cambian de sentido todos los arcos interiores, y la fórmula de la ganancia deja de ser correcta. RouteLab las rechaza al construir la instancia (`CA-9`, `PA-2`).
- En esta fase se aplica **sobre la ruta de Nearest Neighbor** (estrategia «NN + 2-opt»), nunca como algoritmo independiente.

## 3. Ejemplo resuelto a mano

Se parte de la ruta que devuelve Nearest Neighbor con la matriz de comparación (depósito `A`): `A-B 6`, `A-C 2`, `A-D 1`, `B-C 9`, `B-D 7`, `C-D 5`.

Ruta inicial: **`A→D→C→B→A`**, distancia **21**.

El recorrido se representa como lista `t = [A, D, C, B]` (el depósito, una sola vez) con `m = 4` nodos. Las aristas son `(t[i], t[i+1])` y la última cierra contra `t[0]`. Un movimiento `(i, k)` con `1 ≤ i < k ≤ m−1` invierte `t[i..k]`.

Ganancia: `δ = d(t[i−1], t[k]) + d(t[i], t[k+1]) − d(t[i−1], t[i]) − d(t[k], t[k+1])`.

**Pasada 1** sobre `[A, D, C, B]` (21):

| Movimiento | Quita | Añade | δ | Nueva ruta | Coste |
|---|---|---|---|---|---|
| (1,2) | `A-D` 1, `C-B` 9 | `A-C` 2, `D-B` 7 | +9−10 = **−1** | `A→C→D→B→A` | 20 |
| (1,3) | `A-D` 1, `B-A` 6 | `A-B` 6, `D-A` 1 | +7−7 = **0** | `A→B→C→D→A` | 21 |
| (2,3) | `D-C` 5, `B-A` 6 | `D-B` 7, `C-A` 2 | +9−11 = **−2** | `A→D→B→C→A` | **19** |

Mejor movimiento: (2,3) con δ = −2. Se aplica.

**Pasada 2** sobre `[A, D, B, C]` (19):

| Movimiento | Quita | Añade | δ | Nueva ruta | Coste |
|---|---|---|---|---|---|
| (1,2) | `A-D` 1, `B-C` 9 | `A-B` 6, `D-C` 5 | +11−10 = **+1** | `A→B→D→C→A` | 20 |
| (1,3) | `A-D` 1, `C-A` 2 | `A-C` 2, `D-A` 1 | +3−3 = **0** | `A→C→B→D→A` | 19 |
| (2,3) | `D-B` 7, `C-A` 2 | `D-C` 5, `B-A` 6 | +11−9 = **+2** | `A→D→C→B→A` | 21 |

Ningún δ es negativo: el algoritmo **para**.

**Resultado:** `A → D → B → C → A`, distancia **19**.

Comprobación: la fuerza bruta da también 19, pero en `A→C→B→D→A` (2+9+7+1). Son el mismo ciclo recorrido en sentido inverso: la heurística acierta el coste y la fuerza bruta elige el sentido lexicográficamente menor (`PA-5`, `CA-3`).

## 4. Pseudocódigo

```
constante EPS = 1e-9        # las distancias son double

función twoOpt(instancia, rutaInicial):
    t   = nodos de rutaInicial sin el depósito final    # t[0] = depósito
    m   = |t|
    si m <= 3: devolver rutaInicial                     # sin destinos o sin tramo interior que invertir

    repetir:
        mejorDelta = 0
        mejorPar   = null
        para i = 1 .. m-2:
            para k = i+1 .. m-1:
                j     = (k + 1) mod m
                delta = d(t[i-1], t[k]) + d(t[i], t[j])
                      - d(t[i-1], t[i]) - d(t[k], t[j])

                si delta >= -EPS: continuar              # no mejora de forma significativa

                si delta < mejorDelta - EPS:
                    mejorDelta = delta
                    mejorPar   = (i, k)
                si no si |delta - mejorDelta| <= EPS
                         y esMenor(t, i, k, mejorPar.i, mejorPar.k):
                    mejorPar   = (i, k)                  # desempate lexicográfico (PA-5)

        si mejorPar == null: terminar                    # óptimo local
        invertir(t, mejorPar.i, mejorPar.k)

    devolver SOLVED(t + [depot], coste(t))
```

Tres detalles que fijan el comportamiento y no son opcionales:

1. **Mejor mejora por pasada**, no *first-improvement*: se evalúan todos los pares `(i, k)` y se aplica el de mayor ganancia. Es lo que describe `PA-5` y lo que produce el resultado del §3.
2. **Comparación con `EPS`**: un movimiento solo se aplica si `delta < -EPS`; un `delta` igual a `-EPS` no cuenta como mejora. El filtro `delta >= -EPS: continuar` es deliberado: evita el caso límite en el que `mejorPar` aún es `null` y un movimiento de `-EPS` podría colarse en el desempate.
3. **Desempate lexicográfico sin copiar la ruta**: `esMenor(...)` compara las dos rutas candidatas sobre la marcha (con un mapeo de índices de la inversión) en `O(N)` y `O(1)` de espacio adicional. Así no se materializa una lista por movimiento. El coste temporal del desempate se contabiliza en §5.

Con cero destinos, `t = [depot]`, `m = 1`, y el early return devuelve `[depot]` sin movimientos (`CA-10`).

## 5. Complejidad

- **Por pasada: O(N²)** para calcular `δ`. Hay `(m−1)(m−2)/2` pares `(i, k)`, es decir `O(N²)`, y cada uno se evalúa en tiempo constante porque la ganancia solo mira cuatro aristas.
- **Desempate: O(N) por comparación**. Cuando dos movimientos empatan dentro de `EPS`, `esMenor(...)` recorre las rutas candidatas hasta el primer nombre distinto. Si hay muchos empates, una pasada puede llegar a `O(N³)`; en el caso habitual, con pocos empates, domina el `O(N²)` de `δ`.
- **Total: O(N² · P) típico y O(N³ · P) en el peor caso**, con `P` = número de pasadas hasta el óptimo local. Cada pasada reduce la distancia más de `EPS`. No se fija una cota teórica para `P`; en la práctica es pequeño (habitualmente `P < N`).
- **Espacio: O(1)** adicional sobre la ruta (que ocupa `O(N)`); la matriz de distancias ya está en la instancia. `esMenor(...)` compara sin materializar la candidata, así que no se crea una lista auxiliar por movimiento.

## 6. Cuándo falla o da malas soluciones

**Óptimo local.** Contraejemplo de 5 nodos, depósito `A`:

`A-B 3`, `A-C 1`, `A-D 3`, `A-E 3`, `B-C 1`, `B-D 2`, `B-E 2`, `C-D 3`, `C-E 1`, `D-E 3`.

- Nearest Neighbor: `A→C` (1) → desde `C`, `B` y `E` empatan a 1 → desempate lexicográfico elige `B` → desde `B`, `D` y `E` empatan a 2 → elige `D` → `E` (3) → `A` (3). Total **10**, ruta `A→C→B→D→E→A`.
- 2-opt sobre `[A, C, B, D, E]`:

  | Movimiento | δ | Coste |
  |---|---|---|
  | (1,2) | +3 | 13 |
  | (1,3) | 0 | 10 |
  | (1,4) | 0 | 10 |
  | (2,3) | +1 | 11 |
  | (2,4) | 0 | 10 |
  | (3,4) | 0 | 10 |

  Ningún movimiento mejora → **se detiene en 10**.
- Óptimo real: `A→C→E→B→D→A` = 1 + 1 + 2 + 2 + 3 = **9** (y su inverso `A→D→B→E→C→A`). Para llegar a él haría falta mover `E` dos posiciones, cosa que ninguna inversión única consigue desde `A→C→B→D→E→A`.

Conclusión: **2-opt nunca empeora la ruta de partida, pero puede quedarse un 11 % por encima del óptimo** en una instancia de solo 5 nodos. Es exactamente el fenómeno que la fase quiere que el usuario vea en el comparador.

Otras limitaciones:
- **Matrices asimétricas:** la fórmula de `δ` no es válida. La fase las rechaza (`CA-9`).
- **Empates tratados como mejora:** si se usase `delta <= 0` en lugar de `delta < -EPS`, el algoritmo podría entrar en un ciclo de inversiones de coste cero y no terminar. El caso límite `delta == -EPS` tampoco cuenta como mejora.
- **Distancias decimales:** comparar con `==` sin tolerancia haría que el resultado dependiera de errores de redondeo; por eso `EPS`.

## 7. Tests que lo validan

| Caso | Entrada | Esperado |
|---|---|---|
| Ejemplo base | NN sobre la matriz de comparación (21) | `A→D→B→C→A`, **19** (`CA-3`) |
| Nunca empeora | Cualquier instancia de ≤ 8 nodos | `coste(final) ≤ coste(inicial)` siempre |
| Óptimo local | Instancia de §6 | Se queda en **10**; el óptimo es **9** |
| Coincide con el óptimo | Matriz de referencia | NN ya da 80; 2-opt no lo cambia |
| Distancias decimales | NN sobre la matriz `1.5/2.25/3.75/0.5/1.25/2.5` (8.25) | `A→B→D→C→A`, **7.5** (`RNF-4`) |
| Sin destinos | Solo `A` | `[A]`, **0**, sin movimientos |
| Un destino | `A-B 10` | `A→B→A`, **20**, sin movimientos |
| Empate entre movimientos | Movimientos con el mismo δ | Se elige el que produce la ruta lexicográficamente menor (`PA-5`) |
| Determinismo | Misma entrada, dos ejecuciones | Mismo resultado (`CA-7`) |
| Estructura | Cualquier resultado | Empieza y acaba en el depósito y visita cada destino una vez (`CA-4`) |
| Explicabilidad | Cualquier resultado | La suma de tramos es igual a `totalDistance` (`CA-8`) |
