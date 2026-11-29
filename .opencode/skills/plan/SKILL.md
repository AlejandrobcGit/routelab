---
name: plan
description: Genera el plan técnico de una fase a partir de su spec, verificándolo contra la constitución.
argument-hint: "<número de fase>"
disable-model-invocation: true
---

Genera `plan.md` para la fase **$ARGUMENTS** (carpeta `specs/00N-*/`).

## Pasos
1. Lee `spec.md` de la fase, `constitution.md`, `docs/tech.md` y los ADR existentes.
2. Si la spec tiene preguntas abiertas sin resolver, indícalas y pregunta antes de continuar.
3. Incluye en `plan.md`:
   - **Verificación contra la constitución**: un check por principio (P1–P8). Si alguno se viola, detente y explícalo.
   - **Arquitectura** por módulo (`routing-engine`, `routelab-api`, `routelab-web`) con flujo de datos.
   - **Decisiones técnicas** en tabla: decisión · alternativa descartada · motivo.
   - **Complejidad esperada** de cada algoritmo.
   - **Estrategia de pruebas** (motor, API, frontend, manual).
   - **Riesgos** y mitigación.
4. Genera `data-model.md` y `contracts/api.md` si la fase los necesita.
5. Para cada algoritmo nuevo, comprueba que existe su documento en `docs/algorithms/`; si no, aplica la skill `algorithm-doc` y créalo **antes** de seguir.
6. Para decisiones arquitectónicas relevantes (proveedor externo, solver, ejecutor asíncrono...), usa la skill `adr`.
7. No añadas tecnologías que la fase no necesite (principio 6).

## Al terminar
Resume las decisiones clave y **espera mi revisión**.
