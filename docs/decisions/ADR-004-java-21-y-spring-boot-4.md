# ADR-004 — Java 21 y Spring Boot 4.1.x

**Estado:** Aceptada

## Contexto
El proyecto arranca en noviembre de 2026. Spring Boot 3.5, última línea 3.x, dejó de recibir parches gratuitos el 30 de junio de 2026. Spring Boot 4.0 los deja de recibir el 31 de diciembre de 2026. Spring Boot 4.1 salió en junio de 2026 con soporte gratuito hasta julio de 2027 (según endoflife.date; verificar en spring.io antes de crear el proyecto).

## Opciones consideradas
1. Java 21 + Spring Boot 3.5.x (el más documentado, pero sin soporte gratuito).
2. Java 21 + Spring Boot 4.0.x (soporte gratuito solo hasta diciembre de 2026).
3. Java 21 + Spring Boot 4.1.x.

## Decisión
Opción 3. Java 21 como LTS: suficiente para el proyecto y compatible con Boot 4.x. Java 25 queda como posible actualización futura, no se adopta ahora.

## Consecuencias
- (+) Línea con soporte durante todo el desarrollo previsto.
- (+) Sin migración 3.x → 4.x a mitad de proyecto.
- (−) Menos tutoriales y respuestas antiguas aplican tal cual: **los starters cambiaron de nombre** (p. ej. `spring-boot-starter-web` → `spring-boot-starter-webmvc`). Generar el proyecto con start.spring.io y no copiar dependencias de ejemplos antiguos.
- (−) `routing-engine` no se ve afectado: es Java puro (ADR-001).
- Revisar este ADR si el desarrollo se prolonga más allá de mediados de 2027.
