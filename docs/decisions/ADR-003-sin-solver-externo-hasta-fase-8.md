# ADR-003 — Sin solver externo hasta la Fase 8

**Estado:** Aceptada

## Contexto
Un solver avanzado (p. ej. OR-Tools) resuelve VRP con restricciones, pero oculta el problema que se quiere estudiar.

## Decisión
Las fases 1–7 usan solo algoritmos propios. En la Fase 8 se integra un solver como **un `RouteOptimizer` más**, sin eliminar los propios. La elección concreta del solver se registrará en un nuevo ADR al iniciar la Fase 8.

## Consecuencias
- (+) El aprendizaje es completo y la comparación final es significativa.
- (−) Las soluciones de fases 4–7 serán de menor calidad que las de un solver; es esperado y es parte de lo que se mide.
