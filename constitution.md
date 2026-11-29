# Constitución de RouteLab

Estos principios prevalecen sobre cualquier spec, plan o tarea. Si una spec los contradice, se corrige la spec.

## Principios no negociables

1. **Cada fase termina en una aplicación funcional y demostrable.** Ninguna fase se limita a preparar infraestructura para el futuro. Sin fase cerrada no se abre la siguiente.
2. **Motor desacoplado.** El módulo `routing-engine` no depende de Spring, JPA ni de ninguna librería web. Solo Java estándar (y librerías de test).
3. **Algoritmos propios primero.** No se incorpora un solver externo hasta la Fase 8. Cuando llegue, los algoritmos propios se conservan y siguen disponibles.
4. **Comprensión antes que código.** No se implementa un algoritmo que no se haya documentado antes en `docs/algorithms/` (idea, ejemplo resuelto a mano, complejidad).
5. **Resultados explicables.** Toda solución o fallo del motor incluye el motivo y los datos que lo justifican; nunca solo un booleano o un `null`.
6. **Tecnología bajo demanda.** Cada tecnología (PostgreSQL, PostGIS, Docker, colas, caché...) se añade cuando una fase tiene una necesidad funcional real que la exige.
7. **Complejidad creciente y controlada.** La complejidad técnica crece al ritmo de la funcionalidad del producto, no antes.
8. **La spec es la fuente de verdad.** Si cambia un requisito, se actualiza primero la spec, luego el plan y las tareas, y por último el código.

## Calidad

- Todo algoritmo tiene tests unitarios con **casos resueltos a mano** y comentados.
- Cobertura mínima del módulo `routing-engine`: 80 %.
- Cada fase incluye al menos un escenario de **verificación manual** documentado.
- Los algoritmos son deterministas: misma entrada, misma salida (semilla fija si hay azar).
- Los algoritmos heurísticos se contrastan contra fuerza bruta en instancias pequeñas.

## Estándares

- Java 21 (LTS), Spring Boot 4.1.x (ver ADR-004), TypeScript en modo estricto.
- Nombres de dominio y de código en inglés; documentación en español.
- Commits pequeños, uno por tarea de `tasks.md`, referenciando su ID (`T05`).
- Decisiones de arquitectura relevantes se registran como ADR en `docs/decisions/`.

## Fuera de alcance permanente (salvo cambio de esta constitución)

Sistema cartográfico propio, navegación GPS, información de tráfico propia, app móvil para conductores, seguimiento GPS en tiempo real, facturación, ERP, gestión integral de transporte e IA generativa.

## Enmiendas

Cambiar esta constitución requiere un ADR que explique el motivo.
