---
name: tasks
description: Desglosa el plan de una fase en tareas pequeñas, ordenadas y verificables.
argument-hint: "<número de fase>"
disable-model-invocation: true
---

Genera `tasks.md` para la fase **$ARGUMENTS** a partir de `plan.md` y `spec.md`.

## Reglas
- Tareas pequeñas: una por commit, completable en una sesión.
- IDs consecutivos `T01`, `T02`...
- Cada tarea indica **qué CA, RF o RNF valida**.
- Orden: preparación → motor → tests del motor → API → frontend → cierre.
- La documentación de un algoritmo (`docs/algorithms/`) va **antes** de la tarea que lo implementa.
- Incluye siempre al final: verificación manual, `/analyze N` y `/close-phase N`.
- Termina con una **tabla de trazabilidad** CA → tareas. Si un CA no tiene tarea, añádela.
- No añadas tareas que no se deriven de la spec o del plan.
