# Plan 001 — RouteLab Graph

**Spec:** `spec.md` · **Estado:** Completada

## 1. Verificación contra la constitución

- [x] **P1** Fase funcional y demostrable → API + UI completas.
- [x] **P2** Motor desacoplado → módulo `routing-engine` Java puro.
- [x] **P3** Algoritmo propio → Dijkstra implementado a mano (ADR-002).
- [x] **P4** Comprensión previa → `docs/algorithms/dijkstra.md` ya existe.
- [x] **P5** Resultados explicables → `ShortestPathResult` con estado y motivo.
- [x] **P6** Tecnología bajo demanda → sin base de datos; el grafo viaja en cada petición.

## 2. Arquitectura

```
routelab/
├── routing-engine/
│   └── src/main/java/com/routelab/engine/
│       ├── graph/       Graph, Node, Edge
│       ├── algorithm/   DijkstraSolver
│       └── result/      ShortestPathResult, PathStatus
├── routelab-api/
│   └── src/main/java/com/routelab/api/
│       ├── graph/       GraphController, DTOs, GraphMapper
│       └── error/       ApiExceptionHandler
└── routelab-web/
    └── src/              GraphEditor, ResultPanel, api client, tipos
```

Flujo:

```
React ──POST /api/graph/shortest-path──► Controller ──► Mapper ──► Graph
                                                                    │
                                              DijkstraSolver ◄──────┘
                                                    │
React ◄──────────── JSON ◄──── Mapper ◄── ShortestPathResult
```

## 3. Decisiones técnicas

| Decisión | Alternativa descartada | Motivo |
|---|---|---|
| Lista de adyacencia (`Map<String, List<Edge>>`) | Matriz de adyacencia | Grafos dispersos; es la estructura natural para Dijkstra |
| `PriorityQueue` con reinserción | Decrease-key propio | Java no lo ofrece; misma complejidad asintótica |
| Grafo completo enviado en cada petición | Estado en servidor / BD | API sin estado; evita persistencia prematura (P6) |
| Arista no dirigida modelada como dos arcos | Tipo especial de arista | Reutilizable cuando se necesiten grafos dirigidos |
| Pesos como `double` ≥ 0 validados al construir | Pesos enteros | Distancias decimales futuras |
| Resultado como tipo sellado/enum de estado | Excepciones para "sin camino" | "Sin camino" es un resultado esperado, no un fallo; `reason` obligatorio solo en `NO_PATH` y omitido en `SOLVED` |
| Desempate determinista por nombre de nodo | Orden de inserción | Reproducibilidad (CA-9) |
| Spring Boot 4.1.x + Java 21, starter `spring-boot-starter-webmvc` | Spring Boot 3.5 | 3.5 ya no recibe parches gratuitos (ADR-004). Verificar nombres de starters en start.spring.io |
| Errores de forma de petición vs. dominio | Validar todo en el controlador | `INVALID_REQUEST` se genera en la API para JSON ausente/malformado; los errores del grafo siguen siendo `InvalidGraphException` del motor y se reenvían con sus `details` |
| Medición de RNF-2 (T12) | Medir solo `DijkstraSolver` | Se mide la respuesta HTTP real del endpoint: incluye parseo del grafo y serialización, que son parte de «respuesta». Se usa un grafo determinista de 1 000 nodos / 5 000 aristas, 1 calentamiento + 5 mediciones y mediana < 200 ms |
| Tests de componentes (T13) | Escribirlos sin poder ejecutarlos | `vitest`, `@testing-library/react` y `jsdom` como `devDependencies`, con script `test`, para cumplir §6 y el comando `npm test` de `AGENTS.md`. No afectan a producción |
| Tailwind CSS en T13 | Incorporarlo desde ahora | CSS propio con estilos del proyecto: no hay necesidad funcional que lo exija (principio 6 de la constitución). Se reevaluará en una tarea futura |
| TanStack Query en T13 | Introducirlo con el editor | T13 solo edita el grafo en memoria; la llamada HTTP a la API se introduce en T14 |
| Cliente API en T14 (TanStack Query) | Llamadas `fetch` directas desde el componente | `@tanstack/react-query` v5 (compatible con React 19) con `useMutation`, porque el endpoint es `POST`: gestiona `pending`/`error` y reintentos sin estado artesanal. Los tests mockean `fetch` con `vi.fn`; no se añade MSW |
| URL del endpoint en T14 | Hardcodear `http://localhost:8080` en el cliente | Ruta relativa `/api/graph/shortest-path` + proxy de Vite a `http://localhost:8080`, con `VITE_API_BASE_URL` opcional. Evita CORS y concentra el puerto en un solo sitio |
| Alcance del resultado en T14 | Mostrar el panel completo ya en T14 | T14 muestra solo una línea mínima (coste/camino o motivo de error) para que el flujo sea demostrable; el resaltado SVG y el panel con estilos son de T15 (CA-8) |
| Selección de origen/destino en T14 | Aceptar cualquier texto libre | `<select>` solo con nodos existentes y se limpia la selección si se elimina el nodo. El 400 de la API se sigue mostrando para estados obsoletos (CA-7) |
| Resaltado de la ruta (T15) | Modificar el SVG desde el componente de resultado | `GraphEditor` recibe `highlightPath?: string[]`: resalta los nodos del `path` y las aristas entre pares consecutivos (comparación no orientada, RF-3), con clase CSS y `data-highlighted="true"` para verificarlo sin depender de estilos |
| Panel de resultado (T15) | Mantener la línea mínima de T14 | `ResultPanel` muestra `SOLVED` (coste + ruta), `NO_PATH` (`reason`) y 400 (`code`, `message` y pares `clave: valor` de `details`), además de `pending`: explicabilidad según skill `explainable-results` |
| Estado obsoleto en T15 | Conservar el resultado tras editar el grafo | El resaltado y el panel se limpian al editar el grafo y al iniciar un nuevo cálculo (`mutation.reset()`), para no mostrar una ruta antigua |
| Límites de tests T15/T16 | Duplicar tests de componentes | T15 cubre CA-8 de extremo a extremo en `App` con `fetch` mockeado; T16 se reorienta a tests de componentes adicionales (`ResultPanel` y resaltado en aislamiento) |

Tailwind CSS **no** se incorpora en T13, T14 ni T15 (decisión registrada arriba). TanStack Query se justificó e incorporó en T14 con `useMutation` (decisión registrada arriba). En T13 se añadieron dependencias de **test** (`vitest`, `@testing-library/react`, `jsdom`), requeridas por §6 para poder escribir primero el test. Tampoco se añade `spring-boot-starter-validation`: las validaciones del dominio viven en `routing-engine` (`data-model.md`).

## 4. Complejidad esperada

Dijkstra: tiempo O((V+E) log V), espacio O(V+E). Detalle en `docs/algorithms/dijkstra.md`.

## 5. Visualización (frontend)

Opciones evaluadas:

| Opción | Pros | Contras |
|---|---|---|
| SVG propio | Control total, aprendizaje, sin dependencias | Más trabajo |
| React Flow | Arrastrar nodos listo | Dependencia que oculta parte del dibujo |

**Propuesta:** SVG propio con layout manual (el usuario coloca los nodos con clic). Revisar si resulta demasiado costoso.

## 6. Estrategia de pruebas

- Motor: tests unitarios según skill `routing-tests` (CA-1…CA-6, CA-9, casos límite).
- **RNF-1:** regla implementada como test JUnit en `routing-engine` que escanea `src/main/java/**/*.java` y falla si aparece un import de `org.springframework.` o `jakarta.persistence.`. No añade dependencias: el motor sigue limitado a JDK + JUnit (`docs/tech.md`).
- **RNF-4:** `jacoco-maven-plugin` 0.8.16 en `routing-engine` como plugin de build/test (sin dependencias en producción): `prepare-agent`, `report` y `check` con regla `LINE COVEREDRATIO >= 0.80` sobre el módulo. `mvn verify` falla si la cobertura de líneas baja del 80 %.
- API: tests del mapper (T09) y de integración del endpoint (T11: 200, 400, sin camino). Se usa `spring-boot-starter-test` en scope `test` (versión gestionada por Spring Boot 4.1.3), ya previsto en `docs/tech.md` para Spring Boot Test; no sustituye a las validaciones del motor ni añade dependencias en producción.
- **RNF-2 (T12):** test de integración contra el endpoint real con Tomcat embebido. El grafo se genera con semilla fija (1 000 nodos, 5 000 aristas únicas, sin bucles, con una cadena que garantiza camino de `N000` a `N999`). Tras 1 calentamiento se miden 5 peticiones con `System.nanoTime()` y se exige mediana < 200 ms; cada petición debe devolver `SOLVED` para no medir una salida temprana de error. No se añaden dependencias: se reutiliza `java.net.http.HttpClient`.
- Frontend: tests de componentes para creación de nodos/aristas y resaltado. En T14 se prueba el cliente y el flujo de selección con `fetch` mockeado (`vi.fn`), sin MSW ni servidores de test adicionales. En T15 los tests de aceptación de CA-8 se hacen en `App` (grafo de referencia, resaltado y «Coste: 5»); T16 completará los tests de componentes en aislamiento.
- Manual: guion de la sección 9 de la spec.

## 7. Riesgos

| Riesgo | Mitigación |
|---|---|
| UI de edición de grafos consume más tiempo que el algoritmo | Limitar a clic para crear, formulario para peso; sin arrastrar |
| Confusión entre grafo dirigido y no dirigido en fases futuras | Modelo interno con arcos; ADR en Fase 3 si cambia |
| El test de RNF-2 es sensible a la carga de la máquina | 1 calentamiento y mediana de 5 peticiones en localhost; el arranque del contexto Spring queda fuera de la medición |
