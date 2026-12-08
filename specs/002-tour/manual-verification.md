# Verificación manual — Fase 2 (Tour)

**Fecha:** 2026-12-07 · **Guion:** `spec.md` §9 · **Tareas:** T28, T29

Las comprobaciones automáticas viven en `TourAcceptanceTest` (API real con
`RestTestClient`) y `TourAcceptance.test.tsx` (vista Tour con `fetch` mockeado).
Este documento registra la comprobación visual en navegador y los casos con
valores extremos que complementan la §9.

## 1. Guion de la §9

| Paso | Comprobación | Esperado | Obtenido | Resultado |
|---|---|---|---|---|
| 1 | Instancia vacía (sin depósito) | `Comparar` deshabilitado e indicación de qué falta | `Comparar` deshabilitado y mensaje «Falta el depósito para comparar.»; al escribir `A` se habilita | OK |
| 2 | Matriz de referencia | 80/80/80 en tres filas; ruta `A→B→D→C→A`; suma de tramos 80 (CA-1, CA-2, CA-6, CA-8) | Automático OK; visual equivalente en A11: `80` en las tres filas con la referencia renombrada a `dep1/A/B/C` | OK |
| 3 | Matriz de comparación | NN **21** `A→D→C→B→A`; NN + 2-opt **19** `A→D→B→C→A`; fuerza bruta **19** `A→C→B→D→A` (CA-3) | Confirmado visualmente con depósito `a`: BF `19` `a→C→B→D→a`; NN `21` `a→D→C→B→a`; 2-opt `19` `a→D→B→C→a` | OK |
| 4 | Instancia con 11 destinos | Fuerza bruta rechazada con motivo en su fila; heurísticas responden (CA-5) | Automático OK; visual confirmado en A9: BF rechazada y heurísticas con total `12` | OK |
| 5 | Solo el depósito | `[Depot]` con distancia 0 y mensaje «sin destinos» (CA-10) | Confirmado con `dep1` sin destinos: mensaje «Sin destinos: se comparará [dep1] con distancia 0.» y tres filas resueltas con `dep1`, distancia `0`; el detalle «Sin tramos» está cubierto por la suite automática | OK |
| 6 | Editar una distancia | Resultados y detalle de tramos cambian de forma coherente (CA-6, CA-8) | Automático OK; visual confirmado en A11: al editar `B-C` se limpian tabla y tramos y el total pasa de `80` a `55` | OK |

## 2. Casos extremos en la UI (A1–A14)

| ID | Caso | Entrada | Esperado | Obtenido | Resultado |
|---|---|---|---|---|---|
| A1 | Estado inicial y habilitación | Entrar en la pestaña **Tour** sin depósito; después escribir `A` | `Comparar` deshabilitado con «Falta el depósito para comparar.»; al escribir el depósito se habilita y aparece «Sin destinos: se comparará [A] con distancia 0.» | Confirmado por el usuario el 2026-12-07 | OK |
| A2 | Solo depósito / destinos vacíos | Depósito `dep1`, sin destinos; comparar | Mensaje «Sin destinos: se comparará [dep1] con distancia 0.»; tres filas `[dep1]`, total `0` y «Sin tramos…» | Mensaje confirmado; al comparar, tres filas resueltas con `dep1`, distancia `0` y tiempos `0.116 / 0.055 / 0.04 ms`; el «Sin tramos» está cubierto por la suite automática | OK |
| A3 | Nombre duplicado | Depósito `dep1` y un destino `dep1` | «Los nombres deben ser únicos: dep1 está repetido.» y `Comparar` deshabilitado | Confirmado por el usuario el 2026-12-07 | OK |
| A4 | Un destino con distancia 0 | Depósito `dep1`, destino `A`, `dep1-A = 0` | Ruta `dep1→A→dep1`, total `0`, dos tramos de `0` | Tres filas resueltas con `dep1 → A → dep1`, distancia `0` y tiempos `8.051 / 0.079 / 0.445 ms` | OK |
| A5 | Matriz todo ceros | Depósito `dep1`, destinos `A` y `B`, todas las distancias `0` | Tres filas con total `0` y ruta `dep1→A→B→dep1` (desempate lexicográfico) | Tres filas resueltas con `dep1 → A → B → dep1`, distancia `0` y tiempos `0.082 / 0.033 / 0.054 ms` | OK |
| A6 | Distancias decimales (RNF-4) | Depósito `dep1`, destinos `A`, `B`, `C`: `dep1-A 1.5`, `dep1-B 2.25`, `dep1-C 3.75`, `A-B 0.5`, `A-C 1.25`, `B-C 2.5` | BF `7.5` `dep1→A→C→B→dep1`; NN `8.25` `dep1→A→B→C→dep1`; 2-opt `7.5` `dep1→A→C→B→dep1` | Tres filas resueltas con `7.5 / 8.25 / 7.5` y rutas esperadas; tiempos `0.107 / 0.032 / 0.105 ms` | OK |
| A7 | Empate de rutas | Depósito `dep1`, destinos `A` y `B`: `dep1-A 5`, `dep1-B 5`, `A-B 1` | Las tres estrategias dan `11` en `dep1→A→B→dep1` (desempate lexicográfico) | Tres filas resueltas con `dep1 → A → B → dep1`, distancia `11` y tiempos `0.078 / 0.027 / 0.029 ms` | OK |
| A8 | 10 destinos (límite de la fuerza bruta) | Depósito `dep1`, destinos `A..J`, todas las distancias `1` | Sin aviso de límite; tres filas resueltas con total `11` | Tres filas resueltas con `dep1 → A → … → J → dep1`, distancia `11`; tiempos `982.52 / 0.064 / 0.125 ms` (la fuerza bruta tarda por enumerar `10!` rutas) | OK |
| A9 | 11 destinos (límite excedido) | Depósito `dep1`, destinos `A..K`, todas las distancias `1` | Aviso `role="status"`; fuerza bruta **rechazada** con motivo y `details`; NN y 2-opt resueltas con total `12` | Aviso previo: «La fuerza bruta solo admite 10 destinos: con 11 se rechazará esa fila y las heurísticas seguirán respondiendo.» BF rechazada con «La fuerza bruta admite como máximo 10 destinos; se recibieron 11.» (distancia y tiempo `—`); NN y 2-opt `dep1 → A → … → K → dep1`, total `12`, tiempos `0.08 / 0.111 ms` | OK |
| A10 | Distancias grandes finitas | Depósito `dep1`, destinos `A`, `B`, `C`; referencia × `1 000 000`: `dep1-A 10 000 000`, `dep1-B 15 000 000`, `dep1-C 20 000 000`, `A-B 35 000 000`, `A-C 25 000 000`, `B-C 30 000 000` | Tres filas con total `80 000 000` en `dep1→A→C→B→dep1` y suma de tramos coherente | Tres filas resueltas con `dep1 → A → C → B → dep1`, distancia `80 000 000` y tiempos `0.219 / 0.083 / 0.119 ms` | OK |
| A11 | Edición y recálculo | Con `dep1`, `A`, `B`, `C` y la referencia (`dep1-A 10`, `dep1-B 15`, `dep1-C 20`, `A-B 35`, `A-C 25`, `B-C 30`): comparar (`80`), cambiar `B-C` de `30` a `5` y comparar | Al editar desaparecen tabla y tramos; nueva comparación da `55` en `dep1→A→C→B→dep1` | Primera comparación `80`; al editar `B-C` desaparecieron los resultados; segunda comparación con `55` en las tres filas, tiempos `0.115 / 0.08 / 0.13 ms` | OK |
| A12 | Repetición (CA-7) | Comparar dos veces la misma instancia (la de A11 con `B-C = 5`) | Misma ruta y misma distancia; solo puede variar `elapsedMillis` | Dos ejecuciones con `55` en `dep1→A→C→B→dep1`; tiempos `0.106 / 0.088 / 0.234 ms` y `0.066 / 0.034 / 0.051 ms` | OK |
| A13 | Nombres con espacios | Depósito `" A "`, destinos `" B "` y `" C "`, distancias `A-B 1`, `A-C 2`, `B-C 3` | Se recortan a `A`, `B`, `C`; ruta `A→B→C→A` con total `6` en las tres filas | Confirmado en la UI: tres filas `a → b → c → a` con distancia `6` y tiempos `0.035 / 0.019 / 0.019 ms`; los nombres aparecen sin los espacios. La API ya devolvía `depot:"A"` y el mismo total `6` | OK |
| A14 | Destino sin nombre | Borrar el nombre de un destino | «El destino 1 no tiene nombre.» y `Comparar` deshabilitado | Comportamiento confirmado según lo esperado: mensaje mostrado y `Comparar` deshabilitado | OK |

## 3. Comprobaciones por API

Entradas que la UI no permite introducir o que conviene verificar directamente
contra `POST /api/tour/compare`. Los códigos y `details` coinciden con
`TourIntegrationTest`.

| ID | Caso | Petición | Esperado |
|---|---|---|---|
| P1 | Depósito vacío | `{"depot":"  ","destinations":[],"distances":[[0]]}` | `400 EMPTY_DEPOT` · `details {field:"depot"}` |
| P2 | Destino sin nombre | `{"depot":"A","destinations":[" "],"distances":[[0,1],[1,0]]}` | `400 EMPTY_DESTINATION_NAME` · `details {index:0}` |
| P3 | Nombre duplicado | `{"depot":"A","destinations":["A"],"distances":[[0,1],[1,0]]}` | `400 DUPLICATE_NAME` · `details {name:"A"}` |
| P4 | Fila nula | `{"depot":"A","destinations":["B"],"distances":[[0,1],null]}` | `400 DISTANCE_MATRIX_SHAPE` · `details {expected:"2x2", actual:"null", row:1}` |
| P5 | Celda ausente | `{"depot":"A","destinations":["B"],"distances":[[0,null],[null,0]]}` | `400 MISSING_DISTANCE` · `details {from:"A", to:"B"}` |
| P6 | Distancia no finita | `{"depot":"A","destinations":["B"],"distances":[[0,1e999],[1e999,0]]}` | `400 INVALID_DISTANCE` · `details {from:"A", to:"B", distance:"Infinity"}` |
| P7 | Distancia negativa | `{"depot":"A","destinations":["B"],"distances":[[0,-1],[-1,0]]}` | `400 NEGATIVE_DISTANCE` · `details {from:"A", to:"B", distance:-1.0}` |
| P8 | Diagonal distinta de 0 | `{"depot":"A","destinations":["B"],"distances":[[1,10],[10,0]]}` | `400 NON_ZERO_DIAGONAL` · `details {node:"A", distance:1.0}` |
| P9 | Matriz asimétrica | `{"depot":"A","destinations":["B"],"distances":[[0,10],[12,0]]}` | `400 ASYMMETRIC_DISTANCE` · `details {from:"A", to:"B", forward:10.0, reverse:12.0}` |
| P10 | Cuerpo ausente, malformado o `null` | Sin cuerpo · `{"depot":` · `null` | `400 INVALID_REQUEST` · `details {field:"body"}` |
| P11 | Campo nulo | `destinations:null` o `distances:null` | `400 INVALID_REQUEST` · `details {field:"destinations"}` o `{field:"distances"}` |
| P12 | Solo depósito por API | `{"depot":"A","destinations":[],"distances":[[0]]}` | `200` · tres filas `[A]`, total `0`, `legs:[]` |

## 4. Robustez numérica

| ID | Caso | Qué comprobar | Resultado |
|---|---|---|---|
| R1 | Todas las distancias `1e308` | Si la suma desborda a `Infinity`, comprobar qué devuelve la API (total finito, `"Infinity"` o `500`). Posible hallazgo: la spec exige celdas finitas pero no acota la suma. | **Hallazgo H1, corregido (CA-11)**: antes devolvía `500` genérico; ahora responde `200` con las tres filas `REJECTED`, motivo legible y `details {total:"Infinity", limit:1.7976931348623157E308}`. Con un único tramo `1e308` y total finito sigue devolviendo `200` con `1.0E308`. |
| R2 | Mezcla de `0`, decimales y valores muy grandes | Sin `NaN`; la suma de tramos coincide con el total; la tabla sigue siendo legible | Confirmado por API con `0.5`, `2.25` y `1e100`: las tres filas resuelven con total `1e100`, sin `NaN`, y la suma de tramos coincide. Los valores grandes ya se vieron legibles en A10 y los decimales en A6. |
| R3 | Muchos decimales | No se truncan a entero; el desempate de rutas no cambia por redondeo | Confirmado por API: `1.234567890123456 + 3.456789012345678 + 2.345678901234567 = 7.0370358037037`, sin truncar a entero y con la suma de tramos igual al total. |
| R4 | Nombres largos o con Unicode | Se muestran completos; la unicidad funciona; no rompen la tabla | Confirmado por API con `Depósito Central`, `Parque de la Estación` y `Avenida Ñandú 1234567890`: se conservan completos y el total es `6`. La tabla renderiza el texto sin recortarlo. |

## 5. Comprobaciones transversales

Para cada resultado del comparador:

- La ruta empieza y termina en el depósito y visita cada destino exactamente una vez (CA-4).
- La suma de tramos coincide con `totalDistance` (tolerancia `1e-9`, CA-8).
- Hay siempre tres filas, en el orden BF → NN → NN + 2-opt (CA-6).
- Una fila `REJECTED` no muestra ruta ni ceros engañosos; muestra motivo y `details` (CA-5, CA-6).
- Los tiempos son finitos y `>= 0`.
- La UI no permite comparar con errores de validación y limpia resultados/error al editar.

## 6. Entorno

- Backend: `mvn -pl routelab-api spring-boot:run` (`http://localhost:8080`)
- Frontend: `cd routelab-web && npm run dev` (`http://localhost:5173`)
- Endpoint: `POST http://localhost:8080/api/tour/compare`

## 7. Notas

- El caso **R1** destapó H1 y se resolvió con el cambio de spec **CA-11**: las
  filas cuyo total desborda se rechazan de forma explicable en lugar de devolver
  un `500`.
- Las suites de T28 cubren CA-1, CA-2, CA-3, CA-4, CA-5, CA-6, CA-8 y CA-10 a
  nivel automático; esta checklist añade la confirmación visual y los extremos.
- CA-11 (desbordamiento) se cubre con `TourOverflowTest` y con los dos tests de
  desbordamiento de `TourIntegrationTest`.

## 8. Hallazgos

### H1 — La suma de distancias puede desbordar y produce un 500 no explicable

**Estado: resuelto con CA-11 (opción B).** La estrategia afectada devuelve
`REJECTED` con motivo y `details`; la API responde `200` y las demás filas siguen
disponibles. Implementado en `TourResult.fromTour`, los tres optimizadores y
cubierto por `TourOverflowTest` y `TourIntegrationTest`.

**Evidencia original (2026-12-07):**

- `POST /api/tour/compare` con `depot: "A"`, destinos `B`, `C`, `D` y todas las
  distancias no diagonales `1e308` devuelve `500 Internal Server Error` con el
  cuerpo por defecto de Spring (`timestamp`, `status`, `error`, `path`), sin
  `error` de dominio ni `details`.
- La misma API con un solo tramo `1e308` y total finito devuelve `200` con
  `totalDistance: 1.0E308`, lo que confirma que el problema es la suma, no la
  celda.
- Causa: `Tour.totalDistance()` suma los tramos y desborda a `Infinity`;
  la serialización de un `double` no finito falla y la excepción ocurre fuera
  del `@ExceptionHandler`, por eso no se traduce a la forma del contrato.

**Impacto:** una entrada válida según las reglas actuales (todas las celdas son
finitas) rompe la promesa de resultados explicables y devuelve un 500 opaco.

**Opciones de cambio (decisión tomada: opción B):**

| Opción | Comportamiento | Ventaja | Inconveniente |
|---|---|---|---|
| A | `400` con código nuevo `DISTANCE_OVERFLOW` y `details` (límite y total) | Falla rápido y explica qué reducir | Rechaza toda la petición aunque alguna estrategia pudiera resolver con un total finito |
| B (recomendada) | `200` con la estrategia afectada en `REJECTED`, motivo legible y `details` | Mantiene el comparador y el resto de filas; encaja con el rechazo ya existente de la fuerza bruta | Amplía los motivos de `REJECTED` en la spec |
| C | Rechazar en validación celdas mayores que `Double.MAX_VALUE / (n + 1)` | Garantiza sumas finitas sin tocar los algoritmos | Regla conservadora y dependiente del tamaño; rechaza casos que sí tendrían total finito |

La spec (`CA-11`), el modelo de datos y el contrato de la API ya recogen la
opción B; el código y los tests se actualizaron después.

## 9. Conclusión

Verificación manual completada el 2026-12-07: guion §9 (6/6), batería de UI
A1–A14 (14/14) y robustez R1–R4 (4/4). Los casos P1–P11 están cubiertos por
`TourIntegrationTest` y P12 (solo depósito) por `TourAcceptanceTest`. El único
hallazgo (H1) se corrigió con CA-11 y quedó verificado en vivo y con tests
automáticos.
