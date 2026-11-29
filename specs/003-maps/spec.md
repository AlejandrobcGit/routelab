# Spec 003 — RouteLab Maps

**Estado:** Borrador (refinar con `/specify 3`) · **Fase:** 3 · **Depende de:** 002

## 1. Problema
Trasladar los problemas de grafos artificiales a **ubicaciones reales** y mostrar las rutas sobre un mapa, persistiendo los problemas y resultados.

## 2. Objetivo de aprendizaje
Latitud/longitud, geocodificación, mapas con Leaflet, diferencia entre distancia geométrica y distancia por carretera, PostgreSQL, PostGIS, migraciones.

## 3. Historias de usuario
- **US-1** Introduzco ubicaciones reales (por dirección o clic en el mapa).
- **US-2** Veo la ruta calculada dibujada sobre el mapa.
- **US-3** Comparo distancia geométrica frente a distancia por carretera.
- **US-4** Guardo y recupero problemas y resultados.

## 4. Requisitos funcionales
- **RF-1** `Location` con `id`, `name`, `latitude`, `longitude`.
- **RF-2** Mapa interactivo (OpenStreetMap + Leaflet) para añadir y ver ubicaciones.
- **RF-3** Cálculo de distancia geométrica (Haversine) propio en el motor.
- **RF-4** Obtención de distancia por carretera mediante un servicio externo detrás de una interfaz (`DistanceProvider`), con implementación geométrica como alternativa.
- **RF-5** Persistencia en PostgreSQL/PostGIS: ubicaciones, problemas, rutas y resultados de ejecución.
- **RF-6** Migraciones gestionadas con Flyway.

## 5. Criterios de aceptación
- **CA-1** Haversine entre dos coordenadas conocidas coincide con el valor de referencia con tolerancia ≤ 0,5 %.
- **CA-2** Para el mismo par de ubicaciones, la distancia por carretera es ≥ la geométrica.
- **CA-3** Un problema guardado se recupera con las mismas ubicaciones y el mismo resultado.
- **CA-4** La ruta calculada se dibuja sobre el mapa en el orden de visita.
- **CA-5** Si el servicio externo no responde, la aplicación informa y ofrece usar distancia geométrica.

## 6. Fuera de alcance
Cartografía propia, tráfico, navegación giro a giro.

## 7. Preguntas abiertas
- Proveedor de geocodificación/routing (ADR requerido): límites, coste, licencia.
- ¿Caché de distancias entre pares para no repetir llamadas?
- ¿Se revisa aquí el grafo dirigido (sentidos de circulación)? (ver PA-4 de la spec 001)
- Docker para PostgreSQL/PostGIS en local.
