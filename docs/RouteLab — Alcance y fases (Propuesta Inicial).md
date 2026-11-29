# RouteLab — Alcance y plan de desarrollo por fases

## 1. Propósito

**RouteLab** será una plataforma para **diseñar, calcular, comparar y optimizar rutas de reparto para uno o varios vehículos**.

El proyecto tendrá dos objetivos simultáneos:

### Como aplicación

Resolver progresivamente problemas como:

> Tengo un depósito, una flota y un conjunto de entregas. ¿Cómo debería distribuirlas y ordenarlas para completar el reparto con el menor coste posible respetando las restricciones?

### Como proyecto técnico

Servir como laboratorio para aprender y aplicar:

- grafos;
- algoritmos de caminos mínimos;
- TSP y VRP;
- heurísticas y optimización;
- complejidad computacional;
- modelado de dominio;
- Java;
- Spring Boot;
- React;
- PostgreSQL;
- información geoespacial;
- testing;
- arquitectura;
- procesamiento asíncrono.

---

## 2. Principio fundamental

RouteLab no debe terminar convertido en:

> React → API externa → pintar un resultado.

El **motor de optimización será una pieza independiente del backend** y una parte importante de sus algoritmos iniciales será desarrollada dentro del propio proyecto.

```text
                    RouteLab
                       │
          ┌────────────┼─────────────┐
          │            │             │
        React       Spring Boot   PostgreSQL
                       │
                       ▼
                 Routing Engine
                       │
             ┌─────────┼─────────┐
             ▼         ▼         ▼
           Graph    Algorithms  Constraints
```

Más adelante, los algoritmos propios podrán compararse con optimizadores especializados.

---

## 3. Conceptos principales del dominio

El modelo evolucionará progresivamente hasta representar los siguientes conceptos.

### 3.1. Location

Representa un punto geográfico.

```text
Location
├── id
├── name
├── latitude
└── longitude
```

### 3.2. Depot

Lugar desde el que salen los vehículos y al que regresan al finalizar sus rutas.

### 3.3. Customer / Delivery

Destino de una entrega. Podrá contener progresivamente:

- ubicación;
- peso;
- volumen;
- prioridad;
- ventana horaria;
- tiempo de servicio.

### 3.4. Vehicle

```text
Vehicle
├── capacidad
├── disponibilidad
├── coste
└── características
```

### 3.5. Route

Secuencia ordenada de paradas:

```text
Depot
  ↓
Delivery A
  ↓
Delivery D
  ↓
Delivery B
  ↓
Depot
```

### 3.6. Fleet

Conjunto de vehículos disponibles para realizar las entregas.

---

## 4. Motor de rutas

El núcleo de optimización será intercambiable.

```java
RouteOptimizer
       │
       ├── NearestNeighbor
       ├── TwoOpt
       ├── ...
       └── AdvancedOptimizer
```

El usuario podrá ejecutar diferentes algoritmos sobre el mismo problema y comparar sus resultados. Esta comparación será una funcionalidad propia de RouteLab, no únicamente un detalle interno de implementación.

---

## 5. Función objetivo

Inicialmente, RouteLab buscará:

```text
MINIMIZAR DISTANCIA
```

Posteriormente, la función objetivo evolucionará hacia:

```text
coste =
    distancia
  + tiempo
  + vehículos utilizados
  + penalizaciones
```

Eventualmente se podrán seleccionar diferentes objetivos:

```text
○ Menor distancia
○ Menor tiempo
○ Menor coste
○ Menor número de vehículos
```

---

## 6. Restricciones

Las restricciones se introducirán progresivamente:

- capacidad del vehículo;
- peso;
- volumen;
- horarios;
- ventanas de entrega;
- jornada;
- tiempo de servicio;
- número de vehículos;
- depósitos;
- autonomía, eventualmente.

No se incluirán todas en la primera versión.

---

## 7. Fuera del alcance inicial

RouteLab no intentará construir inicialmente:

- un sistema cartográfico similar a Google Maps;
- navegación GPS;
- información de tráfico propia;
- aplicación móvil para conductores;
- seguimiento GPS en tiempo real;
- facturación;
- ERP;
- gestión integral de transporte;
- inteligencia artificial generativa.

Tampoco se comenzará utilizando un solver avanzado que oculte el problema que se pretende estudiar.

---

# 8. Plan de desarrollo por fases

Cada fase debe terminar con una aplicación funcional, ejecutable y demostrable. Ninguna fase debe limitarse a preparar infraestructura para una funcionalidad futura.

---

## Fase 1 — RouteLab Graph

### Objetivo

Crear la primera aplicación funcional capaz de encontrar el camino más corto entre dos puntos de una red.

### Conocimientos

- grafos;
- vértices;
- aristas;
- pesos;
- listas de adyacencia;
- algoritmo de Dijkstra;
- `PriorityQueue`;
- complejidad computacional;
- tests unitarios.

### Ejemplo

```text
      B
    4/ \7
    /   \
   A     D
    \   /
   2 \ / 3
      C
```

El usuario selecciona:

```text
Origen: A
Destino: D
```

RouteLab devuelve:

```text
MEJOR RUTA

A → C → D

Coste: 5
```

### Frontend

React permitirá:

- crear nodos;
- crear conexiones;
- asignar pesos;
- seleccionar origen y destino;
- visualizar la ruta obtenida.

### Backend

- Java;
- Spring Boot;
- implementación propia de Dijkstra.

### Resultado funcional

> Una aplicación web capaz de encontrar y visualizar el camino de menor coste en un grafo.

---

## Fase 2 — RouteLab Tour

### Objetivo

Calcular un recorrido que, partiendo del depósito, visite todos los destinos y regrese al punto inicial.

Se introduce el **Travelling Salesman Problem (TSP)**.

```text
         A
        / \
       /   \
DEPOT       C
       \   /
        \ /
         B
```

Resultado esperado:

```text
Depot → B → C → A → Depot
```

### Algoritmos

1. Fuerza bruta para problemas pequeños.
2. Nearest Neighbor.
3. 2-opt.

La fuerza bruta permitirá observar experimentalmente por qué TSP escala mal.

### Comparador de algoritmos

```text
Algoritmo             Distancia     Tiempo

Brute Force             83           31 ms
Nearest Neighbor        91            1 ms
NN + 2-opt              84            4 ms
```

### Resultado funcional

> Una aplicación que calcula un recorrido completo y permite comparar diferentes algoritmos.

---

## Fase 3 — RouteLab Maps

### Objetivo

Trasladar los problemas desde grafos artificiales hacia ubicaciones reales.

Se introducen:

- latitud;
- longitud;
- direcciones;
- mapas;
- distancia por carretera.

### Frontend

```text
┌─────────────────────────────────────┐
│                                     │
│             MAPA                    │
│                                     │
│    ●━━━━●                           │
│         ┃                           │
│         ●━━━━━━●                    │
│                                     │
└─────────────────────────────────────┘
```

Tecnologías que se podrán estudiar:

- OpenStreetMap para cartografía;
- Leaflet para el mapa en React;
- un servicio externo de geocodificación o routing cuando sea necesario.

También se estudiará la diferencia entre:

```text
distancia geométrica
```

 y:

```text
distancia real por carretera
```

### Persistencia

En esta fase se incorporan:

- PostgreSQL;
- PostGIS.

Se almacenarán:

- ubicaciones;
- rutas;
- problemas creados;
- resultados de ejecución.

### Resultado funcional

> RouteLab permite introducir ubicaciones reales y visualizar las rutas calculadas sobre un mapa.

---

## Fase 4 — RouteLab Fleet

### Objetivo

Permitir la planificación de rutas para varios vehículos.

```text
V1
V2
V3
```

Con un conjunto de entregas:

```text
20 entregas
```

RouteLab deberá decidir:

- qué vehículo realiza cada entrega;
- en qué orden realiza sus entregas.

Se introduce el **Vehicle Routing Problem (VRP)**.

```text
             DEPOT
          /     |     \
        V1      V2      V3
        │       │       │
       A→D     B→F     C→E
```

### Resultado funcional

> El usuario introduce pedidos y una flota, y RouteLab propone rutas separadas para cada vehículo.

Cada ruta se mostrará con un color distinto sobre el mapa.

---

## Fase 5 — RouteLab Capacity

### Objetivo

Incorporar restricciones de capacidad.

Ejemplo de vehículo:

```text
Capacidad: 500 kg
```

Entregas:

```text
A    120 kg
B    260 kg
C    190 kg
```

RouteLab deberá garantizar:

```text
cargaRuta <= capacidadVehículo
```

Se introduce el **Capacitated Vehicle Routing Problem (CVRP)**.

Inicialmente se trabajará con:

- peso.

Posteriormente se podrá añadir:

- volumen.

### Explicabilidad

RouteLab no debería limitarse a mostrar:

```text
SOLUCIÓN IMPOSIBLE
```

Debería explicar el problema:

```text
No se ha encontrado una solución válida.

Vehículo V2
Capacidad: 500 kg

Pedidos asignados:
A            260 kg
B            310 kg
─────────────────
Total        570 kg

Exceso:       70 kg
```

### Resultado funcional

> RouteLab optimiza una flota sin sobrepasar la capacidad de sus vehículos.

---

## Fase 6 — RouteLab Time

### Objetivo

Incorporar restricciones temporales.

Ejemplos:

```text
Cliente A
Entrega: 10:00 - 12:00

Cliente B
Entrega: 08:30 - 10:30
```

También se añadirá el tiempo de servicio:

```text
Tiempo de descarga: 20 minutos
```

El motor tendrá que simular:

```text
08:00 salida depósito
       ↓
08:37 cliente A
       ↓
20 min descarga
       ↓
08:57 salida
       ↓
09:34 cliente B
```

Se introduce el **Vehicle Routing Problem with Time Windows (VRPTW)**.

### Motor temporal

Se modelarán:

- desplazamiento;
- llegada;
- espera;
- servicio;
- salida;
- retraso.

### Resultado funcional

> RouteLab genera rutas que respetan tanto las capacidades como las ventanas horarias de las entregas.

---

## Fase 7 — RouteLab Cost

### Objetivo

Dejar de considerar que la mejor solución es necesariamente la de menor distancia.

Cada vehículo podrá tener:

```text
costeKm
costeHora
costeFijo
```

También podrán existir penalizaciones por:

- retrasos;
- utilizar vehículos adicionales;
- distancia;
- duración de la ruta.

### Función de coste

```text
Coste =
      km × costeKm
    + horas × costeHora
    + vehículos × costeFijo
    + penalizaciones
```

### Ejemplo

```text
SOLUCIÓN A

123 km
3 vehículos
94 €


SOLUCIÓN B

137 km
2 vehículos
81 €

        ↓

B es económicamente mejor.
```

Esto demuestra que:

> Ruta más corta no equivale necesariamente a solución óptima.

### Resultado funcional

> RouteLab puede buscar la solución logística económicamente más conveniente, no solamente la de menor distancia.

---

## Fase 8 — RouteLab Optimizer

### Objetivo

Comparar las implementaciones propias con una herramienta especializada de optimización.

```text
             RouteOptimizer
                   │
       ┌───────────┼────────────┐
       ▼           ▼            ▼
     NN         NN+2opt     Advanced
    propio        propio       solver
```

Los algoritmos propios se conservarán y seguirán disponibles.

### Comparación

```text
100 entregas / 10 vehículos

Algoritmo            Coste       Tiempo

Nearest Neighbor     481 €        12 ms
NN + 2-opt           423 €       185 ms
Advanced Solver      389 €       4.8 s
```

Se estudiarán:

- calidad de la solución;
- tiempo de ejecución;
- escalabilidad;
- compensación entre velocidad y calidad;
- optimización combinatoria.

### Resultado funcional

> RouteLab se convierte en un laboratorio donde diferentes estrategias de optimización compiten sobre el mismo problema.

---

## Fase 9 — RouteLab Jobs & Performance

### Objetivo

Ejecutar optimizaciones grandes en segundo plano sin bloquear la aplicación.

Ejemplo de API:

```text
POST /optimizations

→ 202 ACCEPTED

jobId = 4281
```

Estados del trabajo:

```text
PENDING
  ↓
RUNNING
  ↓
COMPLETED
```

El frontend consultará el estado y recuperará el resultado cuando esté disponible.

### Conocimientos

- procesamiento asíncrono;
- concurrencia;
- trabajos en segundo plano;
- cancelación;
- timeouts;
- caché;
- métricas;
- rendimiento;
- pruebas con datasets grandes.

### Resultado funcional

> RouteLab puede ejecutar optimizaciones complejas en segundo plano sin bloquear la aplicación.

---

## Fase 10 — RouteLab Final

### Objetivo

Consolidar todas las funcionalidades en una plataforma completa.

```text
                     ROUTELAB

       ┌──────────── PLANIFICACIÓN ────────────┐

         Pedidos
            +
          Flota
            +
      Restricciones
            ↓
       Optimización
            ↓
          Rutas
            ↓
      Mapa interactivo

       └───────────────────────────────────────┘

                ANÁLISIS

        km           tiempo
       coste       vehículos
        │              │
        └──────┬───────┘
               ▼
        Comparación algoritmos
```

El usuario podrá:

- crear un problema de rutas;
- definir ubicaciones, entregas y vehículos;
- configurar restricciones;
- guardar el problema;
- ejecutar diferentes algoritmos;
- visualizar las rutas;
- consultar resultados históricos;
- comparar calidad, coste y tiempo de ejecución.

### Resultado funcional

> Una plataforma completa para diseñar, optimizar, visualizar y comparar problemas de rutas y flotas.

---

# 9. Resumen de evolución

```text
V1  Graph
 │   Dijkstra
 ▼
V2  Tour
 │   TSP + Nearest Neighbor + 2-opt
 ▼
V3  Maps
 │   mapas reales + PostgreSQL + PostGIS
 ▼
V4  Fleet
 │   varios vehículos + VRP
 ▼
V5  Capacity
 │   CVRP
 ▼
V6  Time
 │   VRPTW
 ▼
V7  Cost
 │   optimización por coste y objetivos
 ▼
V8  Optimizer
 │   algoritmos propios frente a solver
 ▼
V9  Jobs & Performance
 │   asincronía + concurrencia + rendimiento
 ▼
V10 RouteLab Final
     plataforma completa
```

---

# 10. Criterios de desarrollo

Durante el desarrollo se seguirán estas reglas:

1. **Cada fase debe producir una aplicación funcional.**
2. **No se incorporará un algoritmo que no se comprenda previamente.**
3. **El motor se mantendrá independiente de Spring Boot siempre que sea posible.**
4. **Los algoritmos propios no se eliminarán al introducir un solver externo.**
5. **Las tecnologías se añadirán cuando exista una necesidad funcional real.**
6. **Los resultados deberán ser explicables, no solo correctos.**
7. **Cada fase incluirá tests unitarios y casos verificables manualmente.**
8. **La complejidad técnica crecerá junto con la funcionalidad del producto.**

---

# 11. Stack técnico previsto

## Frontend

- React;
- TypeScript;
- Tailwind CSS;
- TanStack Query;
- Leaflet, cuando se incorporen mapas.

## Backend

- Java;
- Spring Boot;
- API REST;
- motor de rutas desacoplado del framework.

## Persistencia

- PostgreSQL;
- PostGIS para información geoespacial;
- Flyway para migraciones.

## Optimización

- algoritmos implementados en el proyecto;
- solver especializado en fases avanzadas.

## Calidad e infraestructura

- JUnit;
- tests de integración;
- Docker;
- CI/CD;
- métricas y observabilidad en las fases correspondientes.

---

# 12. Visión final

RouteLab debe crecer desde una aplicación sencilla que resuelve el camino más corto entre dos nodos hasta una plataforma capaz de planificar flotas con capacidades, ventanas horarias, costes y diferentes estrategias de optimización.

El crecimiento funcional del producto y el aprendizaje técnico deben avanzar juntos:

```text
GRAFOS
  ↓
ALGORITMOS
  ↓
OPTIMIZACIÓN
  ↓
ARQUITECTURA
  ↓
DATOS GEOESPACIALES
  ↓
CONCURRENCIA Y RENDIMIENTO
  ↓
PLATAFORMA COMPLETA
```

El objetivo principal será construir un proyecto atractivo para portfolio y, al mismo tiempo, aumentar de forma progresiva los conocimientos de desarrollo, algoritmia e ingeniería de software.
