---
name: specify
description: Crea o refina la spec de una fase de RouteLab a partir del roadmap. Úsalo antes de empezar una fase.
argument-hint: "<número de fase, ej: 2>"
disable-model-invocation: true
---

Crea o refina la especificación de la fase **$ARGUMENTS**.

La carpeta de la fase es `specs/` + número con 3 dígitos + `-nombre` (ej. fase 2 → `specs/002-tour/`).

## Pasos
1. Lee `constitution.md`, `docs/product.md` y la fila de la fase en `docs/roadmap.md`.
2. Si ya existe `spec.md` (borrador), parte de él: refínalo, no lo sobrescribas a ciegas. Muestra primero los cambios que propones.
3. La spec debe contener, en este orden: problema, objetivo de aprendizaje, historias de usuario (US-n), requisitos funcionales (RF-n), requisitos no funcionales (RNF-n), criterios de aceptación (CA-n), casos límite, fuera de alcance, verificación manual, preguntas abiertas.
4. Cada CA debe ser verificable y, siempre que sea posible, incluir **un ejemplo numérico calculado a mano**.
5. Cada CA referencia el RF o la US que valida.
6. **NO incluyas decisiones técnicas** (clases, librerías, endpoints, esquemas). Eso va en `plan.md`.
7. Lo ambiguo va en "Preguntas abiertas" con una propuesta; no lo decidas en silencio.
8. Comprueba que nada contradice `constitution.md`.

## Al terminar
Lista las preguntas abiertas y **detente a esperar mi revisión**. No generes plan ni tareas.
