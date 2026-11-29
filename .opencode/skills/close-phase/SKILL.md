---
name: close-phase
description: Verifica y cierra una fase de RouteLab, actualizando roadmap y fase activa.
argument-hint: "<número de fase>"
disable-model-invocation: true
---

Cierra la fase **$ARGUMENTS** solo si todo se cumple.

## Pasos
1. Ejecuta el análisis de `/analyze $ARGUMENTS`. Si el veredicto es "No cerrar", detente.
2. Ejecuta todos los tests del motor, la API y el frontend.
3. Verifica que cada CA de la spec tiene test automático o un paso manual documentado y realizado.
4. Verifica que la fase deja una **aplicación funcional y demostrable** (principio 1 de la constitución): arráncala y ejecuta el guion de verificación manual.
5. Si todo pasa:
   - marca la fase como ✅ en `docs/roadmap.md`;
   - actualiza "Fase activa" en `AGENTS.md` a la siguiente;
   - actualiza el estado en `README.md`;
   - la spec pasa a estado "Completada".
6. Si algo falla: **no cierres**; lista lo pendiente.

## Al terminar
Resume qué se aprendió en la fase (3–5 líneas) para el README de portfolio.
