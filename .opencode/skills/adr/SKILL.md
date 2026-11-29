---
name: adr
description: Plantilla para registrar decisiones de arquitectura en docs/decisions. Úsala al elegir entre alternativas técnicas relevantes (solver, proveedor de mapas/routing, modelo de datos, ejecutor asíncrono...).
---

Crea `docs/decisions/ADR-NNN-titulo-en-kebab-case.md`, con NNN consecutivo (consulta los existentes).

## Plantilla
```markdown
# ADR-NNN — Título

**Estado:** Propuesta | Aceptada | Sustituida por ADR-XXX

## Contexto
Qué problema hay y qué fuerzas intervienen.

## Opciones consideradas
1. Opción A
2. Opción B

## Decisión
La elegida y el motivo principal.

## Consecuencias
(+) beneficios
(−) costes y riesgos
Cómo se verificará la decisión.
```

## Reglas
- Siempre al menos **dos opciones** reales.
- Una decisión que contradiga `constitution.md` exige un ADR que enmiende la constitución.
- Enlaza el ADR desde el `plan.md` que lo motivó.
- Los ADR no se borran: se marcan como sustituidos.
