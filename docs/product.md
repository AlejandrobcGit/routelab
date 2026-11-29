# RouteLab — Producto

## 1. Propósito

RouteLab es una plataforma para **diseñar, calcular, comparar y optimizar rutas de reparto para uno o varios vehículos**.

Pregunta que resuelve, de forma progresiva:

> Tengo un depósito, una flota y un conjunto de entregas. ¿Cómo debería distribuirlas y ordenarlas para completar el reparto con el menor coste posible respetando las restricciones?

Doble objetivo:

- **Aplicación:** resolver problemas reales de rutas.
- **Proyecto técnico:** laboratorio para aprender grafos, caminos mínimos, TSP/VRP, heurísticas, complejidad, modelado de dominio, Java, Spring Boot, React, PostgreSQL, datos geoespaciales, testing, arquitectura y procesamiento asíncrono.

Además, debe ser un proyecto atractivo para portfolio.

## 2. Principio fundamental

RouteLab no debe terminar siendo *React → API externa → pintar un resultado*.

El **motor de optimización es una pieza independiente del backend** y buena parte de sus algoritmos iniciales se desarrollan dentro del proyecto.

```
                    RouteLab
                       │
          ┌────────────┼─────────────┐
        React       Spring Boot   PostgreSQL
                       │
                 Routing Engine
             ┌─────────┼─────────┐
           Graph    Algorithms  Constraints
```

## 3. Modelo de dominio (evoluciona por fases)

| Concepto | Descripción | Aparece en |
|---|---|---|
| **Location** | Punto geográfico: `id`, `name`, `latitude`, `longitude` | Fase 3 (en la 1 son nodos abstractos) |
| **Depot** | Origen y destino final de las rutas de los vehículos | Fase 2 |
| **Customer / Delivery** | Destino de entrega. Progresivamente: ubicación, peso, volumen, prioridad, ventana horaria, tiempo de servicio | Fases 2–6 |
| **Vehicle** | Capacidad, disponibilidad, coste, características | Fases 4–7 |
| **Route** | Secuencia ordenada de paradas `Depot → A → D → B → Depot` | Fase 2 |
| **Fleet** | Conjunto de vehículos disponibles | Fase 4 |

## 4. Motor de rutas intercambiable

```
RouteOptimizer
   ├── NearestNeighbor
   ├── TwoOpt
   ├── ...
   └── AdvancedOptimizer
```

El usuario puede ejecutar distintos algoritmos sobre el mismo problema y **comparar resultados**. La comparación es una funcionalidad del producto, no un detalle interno.

## 5. Función objetivo

Inicial: `MINIMIZAR DISTANCIA`.

Evolución:

```
coste = distancia + tiempo + vehículos utilizados + penalizaciones
```

Objetivos seleccionables (Fase 7): menor distancia, menor tiempo, menor coste, menor número de vehículos.

## 6. Restricciones (introducidas progresivamente)

Capacidad del vehículo · peso · volumen · horarios · ventanas de entrega · jornada · tiempo de servicio · número de vehículos · depósitos · autonomía (eventual).

No se incluyen todas en la primera versión.

## 7. Fuera del alcance inicial

- Sistema cartográfico similar a Google Maps.
- Navegación GPS.
- Información de tráfico propia.
- App móvil para conductores.
- Seguimiento GPS en tiempo real.
- Facturación, ERP, gestión integral de transporte.
- IA generativa.
- Usar un solver avanzado que oculte el problema que se pretende estudiar (hasta la Fase 8).

## 8. Visión final

Una plataforma capaz de planificar flotas con capacidades, ventanas horarias, costes y diferentes estrategias de optimización, donde el crecimiento del producto y el aprendizaje técnico avanzan juntos:

```
GRAFOS → ALGORITMOS → OPTIMIZACIÓN → ARQUITECTURA
      → DATOS GEOESPACIALES → CONCURRENCIA Y RENDIMIENTO → PLATAFORMA COMPLETA
```
