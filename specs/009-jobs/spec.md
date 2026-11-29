# Spec 009 — RouteLab Jobs & Performance

**Estado:** Borrador (refinar con `/specify 9`) · **Fase:** 9 · **Depende de:** 008

## 1. Problema
Las optimizaciones grandes no pueden bloquear la aplicación: deben ejecutarse en segundo plano y poder consultarse, cancelarse y medirse.

## 2. Objetivo de aprendizaje
Procesamiento asíncrono, concurrencia, trabajos en segundo plano, cancelación, timeouts, caché, métricas, pruebas de rendimiento.

## 3. Historias de usuario
- **US-1** Lanzo una optimización y recibo un identificador de trabajo al instante.
- **US-2** Consulto el estado y obtengo el resultado cuando termina.
- **US-3** Puedo cancelar un trabajo en curso.
- **US-4** Veo métricas de duración y uso.

## 4. Requisitos funcionales
- **RF-1** `POST /optimizations` → `202 Accepted` con `jobId`.
- **RF-2** Estados: `PENDING → RUNNING → COMPLETED | FAILED | CANCELLED | TIMED_OUT`.
- **RF-3** `GET /optimizations/{id}` devuelve estado y, si procede, resultado.
- **RF-4** `DELETE /optimizations/{id}` cancela cooperativamente (el motor comprueba la interrupción).
- **RF-5** Timeout configurable por trabajo.
- **RF-6** Caché de distancias/resultados para problemas idénticos.
- **RF-7** Métricas expuestas (duración, cola, tasa de fallos).

## 5. Criterios de aceptación
- **CA-1** `POST /optimizations` responde en < 200 ms con `202` y `jobId`, independientemente del tamaño del problema.
- **CA-2** El estado transita por `PENDING → RUNNING → COMPLETED` y el resultado coincide con el de la ejecución síncrona.
- **CA-3** Cancelar un trabajo `RUNNING` lo deja en `CANCELLED` en un tiempo acotado.
- **CA-4** Superado el timeout, el trabajo queda `TIMED_OUT` y conserva la mejor solución parcial si existe.
- **CA-5** Dos trabajos concurrentes no se interfieren.
- **CA-6** Un problema idéntico ya resuelto se sirve desde caché y se indica.
- **CA-7** El frontend hace *polling* y muestra el progreso sin bloquearse.

## 6. Fuera de alcance
Colas externas (Kafka/RabbitMQ) salvo que el ADR lo justifique; escalado horizontal.

## 7. Preguntas abiertas
- Ejecutor: `ExecutorService` propio vs `@Async` vs cola externa (ADR).
- Persistencia del estado de los trabajos (¿sobrevive a un reinicio?).
- Polling vs SSE/WebSocket para el estado.
