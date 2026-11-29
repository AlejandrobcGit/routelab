# RouteLab — Instrucciones para el agente

## Antes de escribir código
1. Lee `constitution.md` y la spec de la **fase activa** (ver abajo).
2. Si algo no está en la spec, pregunta o propón cambiarla. No improvises requisitos.
3. Si vas a añadir un algoritmo, aplica la skill `algorithm-doc` ANTES de codificar.

## Fase activa
`specs/001-graph/`

## Estructura del repositorio
```
routelab/
├── routing-engine/   Java puro. Sin Spring, sin JPA, sin web.
├── routelab-api/     Spring Boot. Expone el motor por REST.
├── routelab-web/     React + TypeScript.
├── docs/
└── specs/
```

## Comandos
- Tests del motor: `mvn -pl routing-engine test`
- Arrancar API: `mvn -pl routelab-api spring-boot:run`
- Frontend: `cd routelab-web && npm install && npm run dev`
- Tests frontend: `cd routelab-web && npm test`

## Reglas duras
- `routing-engine` NUNCA importa `org.springframework.*` ni `jakarta.persistence.*`.
- No añadas dependencias sin justificarlas en `plan.md`.
- No uses librerías de grafos ni solvers externos antes de la Fase 8.
- Implementa **una tarea** de `tasks.md` por ejecución y márcala solo si sus tests pasan.
- Los resultados del motor son explicables (ver skill `explainable-results`).
- Nombres de dominio en inglés; documentación en español.
- Stack fijado en ADR-004: Java 21 + Spring Boot 4.1.x. No copies dependencias de ejemplos de Spring Boot 3.x sin verificar los nombres de los starters.
- Si descubres que la spec es errónea: detente, propón el cambio en la spec y espera confirmación.

## Skills y comandos disponibles
Flujo: `/specify`, `/plan`, `/tasks`, `/implement`, `/analyze`, `/close-phase`.
Conocimiento: `algorithm-doc`, `routing-tests`, `explainable-results`, `adr`.

## Herramienta: OpenCode
- Las skills viven en `.opencode/skills/` (fuente de verdad: edita siempre ahí).
- Los comandos de barra están en `.opencode/commands/` y cargan las skills por su ID.
- No ejecutes `/init`: `AGENTS.md` ya existe.
- Con modelos gratuitos: una tarea por vez, y ejecuta los tests tú mismo antes de dar una tarea por buena.
