# Spec 010 — RouteLab Final

**Estado:** Borrador (refinar con `/specify 10`) · **Fase:** 10 · **Depende de:** 009

## 1. Problema
Consolidar todas las funcionalidades en una plataforma completa, cohesionada y presentable como proyecto de portfolio.

## 2. Objetivo
Flujo extremo a extremo: **Pedidos + Flota + Restricciones → Optimización → Rutas → Mapa interactivo**, más un área de **análisis** que compara km, tiempo, coste, vehículos y algoritmos.

## 3. Historias de usuario
- **US-1** Creo un problema de rutas completo (ubicaciones, entregas, vehículos, restricciones).
- **US-2** Lo guardo y lo recupero más tarde.
- **US-3** Ejecuto distintos algoritmos y visualizo las rutas.
- **US-4** Consulto resultados históricos.
- **US-5** Comparo calidad, coste y tiempo de ejecución.

## 4. Requisitos funcionales
- **RF-1** Gestión de problemas: crear, editar, duplicar, guardar, eliminar.
- **RF-2** Historial de ejecuciones por problema.
- **RF-3** Panel de análisis comparativo entre ejecuciones y algoritmos.
- **RF-4** Empaquetado con Docker Compose (API, web, PostgreSQL/PostGIS).
- **RF-5** CI/CD: build y tests en cada cambio.
- **RF-6** Observabilidad: logs estructurados y métricas.
- **RF-7** Documentación de portfolio: README con capturas, arquitectura y decisiones.

## 5. Criterios de aceptación
- **CA-1** `docker compose up` levanta toda la plataforma desde cero.
- **CA-2** Un usuario nuevo completa el flujo US-1 → US-5 sin ayuda, siguiendo la guía de verificación.
- **CA-3** El pipeline de CI ejecuta tests del motor, API y frontend y falla si alguno rompe.
- **CA-4** El README permite entender qué hace RouteLab y qué se aprendió en cada fase.
- **CA-5** Los criterios de aceptación de las fases 1–9 siguen pasando (regresión).

## 6. Fuera de alcance
Autenticación multiusuario, facturación, app móvil, seguimiento en tiempo real.

## 7. Preguntas abiertas
- ¿Despliegue público (demo online) o solo local?
- ¿Datos de ejemplo precargados para la demo?
