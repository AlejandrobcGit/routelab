# ADR-001 — El motor de rutas es independiente de Spring

**Estado:** Aceptada

## Contexto
RouteLab es un laboratorio de algoritmos. Si el motor dependiera de Spring o de la persistencia, sería difícil de testear, de reutilizar y de comparar con otros optimizadores.

## Opciones consideradas
1. Motor dentro de la aplicación Spring Boot (clases anotadas, repositorios).
2. Módulo Maven separado `routing-engine`, Java puro.

## Decisión
Opción 2. `routing-engine` solo depende del JDK. `routelab-api` adapta las peticiones REST al modelo del motor.

## Consecuencias
- (+) Tests unitarios rápidos, sin contexto de Spring.
- (+) Fácil intercambiar optimizadores (`RouteOptimizer`) y añadir el solver en Fase 8.
- (−) Hay que mantener mapeos DTO ↔ modelo del motor.
- Regla verificable en `/analyze`: ningún import de `org.springframework.*` en `routing-engine`.
