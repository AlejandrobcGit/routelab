# Verificación manual — Fase 1

**Fecha:** 2026-11-30 · **Guion:** `spec.md` §9 · **Tarea:** T17

| Paso | Comprobación | Esperado | Obtenido | Resultado |
|---|---|---|---|---|
| 1 | Crear los 4 nodos y las 4 aristas de referencia | 4 nodos y 4 aristas visibles | 4 nodos y 4 aristas visibles | OK |
| 2 | Calcular A → D | `A → C → D`, coste 5; A, C, D y A-C, C-D resaltados (CA-1, CA-8) | `Coste: 5` · `Ruta: A → C → D`; A, C, D y A-C, C-D resaltados | OK |
| 3 | Añadir E aislado y calcular A → E | `NO_PATH` con motivo legible (CA-3) | Mensaje de `NO_PATH` mostrado | OK |
| 4 | Crear una arista con peso −1 | Rechazo con mensaje explicable (CA-4) | Arista con peso −1 rechazada con mensaje | OK |

Verificación visual confirmada por el usuario el 2026-11-30.

## Comprobaciones por API

| Caso | Petición | Esperado | Obtenido | Resultado |
|---|---|---|---|---|
| CA-1 | Grafo de referencia, A → D | 200 `SOLVED`, ruta `A → C → D`, coste 5 | `200` · `{"status":"SOLVED","path":["A","C","D"],"totalCost":5.0}` | OK |
| CA-3 | Nodos A y E sin aristas, A → E | 200 `NO_PATH` con motivo | `200` · `{"status":"NO_PATH","path":[],"totalCost":0.0,"reason":"No existe camino entre A y E: pertenecen a componentes desconectadas."}` | OK |
| CA-4 | Arista A-B con peso −1 | 400 `NEGATIVE_WEIGHT` con `details` | `400` · `{"error":"NEGATIVE_WEIGHT","message":"La arista A-B tiene peso -1.0. Los pesos deben ser >= 0.","details":{"to":"B","from":"A","weight":-1.0}}` | OK |

## Entorno

- Backend: `mvn -pl routelab-api spring-boot:run` (`http://localhost:8080`)
- Frontend: `cd routelab-web && npm run dev` (`http://localhost:5173`)
