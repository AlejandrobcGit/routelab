---
name: analyze
description: Revisión de solo lectura de la coherencia entre spec, plan, tareas y código de una fase.
argument-hint: "<número de fase>"
disable-model-invocation: true
---

**Solo lectura. No modifiques ningún archivo.**

Analiza la fase **$ARGUMENTS** y comprueba:

1. **Cobertura:** cada RF, RNF y CA de la spec tiene al menos una tarea que lo cubre (tabla de trazabilidad).
2. **Sobra:** ninguna tarea implementa algo que no esté en la spec o el plan.
3. **Constitución:** el plan y el código no violan `constitution.md`. En concreto:
   - ningún import `org.springframework.*` o `jakarta.persistence.*` en `routing-engine`;
   - ninguna librería de grafos/solver antes de la Fase 8;
   - todo algoritmo implementado tiene su documento en `docs/algorithms/`.
4. **Contratos:** los endpoints implementados coinciden con `contracts/api.md`.
5. **Modelo:** las clases coinciden con `data-model.md`.
6. **Tests:** cada CA tiene un test automático o un paso de verificación manual.
7. **Preguntas abiertas:** ninguna sigue sin resolver si la tarea que depende de ellas ya está hecha.

## Salida
Tabla: `hallazgo · gravedad (alta/media/baja) · archivo · corrección propuesta`.
Termina con un veredicto: **OK para cerrar**, **OK con avisos** o **No cerrar**.
