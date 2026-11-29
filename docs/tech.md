# Stack técnico

Principio: las tecnologías se añaden cuando exista una necesidad funcional real (constitución, principio 6).

## Frontend
- React + TypeScript (estricto)
- Tailwind CSS (previsto; no usado en Fase 1, ver plan 001 §3)
- TanStack Query
- Leaflet (desde Fase 3)

## Backend
- Java 21 (LTS)
- Spring Boot 4.1.x (ver ADR-004), API REST
- Maven multi-módulo
- Motor de rutas desacoplado del framework (`routing-engine`)

## Persistencia (desde Fase 3)
- PostgreSQL
- PostGIS
- Flyway (migraciones)

## Optimización
- Algoritmos propios (Fases 1–7)
- Solver especializado (Fase 8, candidato a decidir en ADR)

## Calidad e infraestructura
- JaCoCo 0.8.16 (cobertura de líneas del motor; plugin de build, no dependencia)
- JUnit 5, tests de integración (Spring Boot Test; `RestTestClient` disponible en Boot 4)
- Vitest / React Testing Library en frontend
- Docker (cuando haya PostgreSQL)
- CI/CD (GitHub Actions, propuesto)
- Métricas y observabilidad en las fases 9–10

## Módulos Maven

| Módulo | Responsabilidad | Dependencias permitidas |
|---|---|---|
| `routing-engine` | Grafos, algoritmos, restricciones, costes | Solo JDK (+ JUnit en test) |

JaCoCo se declara como plugin de build en `routing-engine`, no como dependencia: el motor sigue limitado a JDK + JUnit en tiempo de test.
| `routelab-api` | REST, validación, persistencia, orquestación | `routing-engine`, Spring |
| `routelab-web` | UI | npm |

## Servicios externos previstos
- OpenStreetMap (teselas del mapa) — Fase 3
- Servicio de geocodificación / routing por carretera — Fase 3 (a decidir en ADR)
