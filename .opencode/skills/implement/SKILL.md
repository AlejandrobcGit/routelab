---
name: implement
description: Implementa la siguiente tarea pendiente (o la indicada) de tasks.md de la fase activa.
argument-hint: "[ID de tarea opcional, ej: T06]"
disable-model-invocation: true
---

## Pasos
1. Lee `AGENTS.md` para saber la fase activa y abre su `tasks.md`.
2. Toma la tarea **$ARGUMENTS**; si está vacío, la primera sin marcar. Comprueba que sus dependencias están hechas.
3. Lee los CA/RF que la tarea valida en `spec.md` y lo relevante de `plan.md`.
4. Si la tarea implementa un algoritmo, verifica que existe su documento en `docs/algorithms/`. Si no, detente y aplica `algorithm-doc`.
5. **Escribe primero el test** que valida el criterio (skill `routing-tests` para el motor) y luego el código.
6. Ejecuta los tests del módulo afectado y, si pasan, el conjunto completo del módulo.
7. Marca la tarea `[x]` en `tasks.md` **solo si los tests pasan**.
8. Una tarea por ejecución. Propón el mensaje de commit con el ID: `T06: DijkstraSolver`.

## Si algo no encaja
Si descubres que la spec o el plan son incorrectos o incompletos: **detente**, explica el problema y propón el cambio en la spec/plan. No lo resuelvas solo en el código.

## Restricciones
- `routing-engine` no importa Spring ni JPA.
- No añadas dependencias que `plan.md` no recoja.
