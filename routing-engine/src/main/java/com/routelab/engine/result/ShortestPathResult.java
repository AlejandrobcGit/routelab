package com.routelab.engine.result;

import java.util.List;

/**
 * Resultado explicable de una consulta (RF-4, RF-5). Inmutable: el camino se copia al construir.
 *
 * <p>En {@code SOLVED}, {@code reason} es {@code null} y el contrato HTTP lo omite; en
 * {@code NO_PATH}, {@code reason} es obligatorio y no vacío, con camino vacío y coste 0.
 */
public record ShortestPathResult(PathStatus status, List<String> path, double totalCost, String reason) {

    public ShortestPathResult {
        if (status == null) {
            throw new IllegalArgumentException("El estado del resultado es obligatorio.");
        }
        if (!Double.isFinite(totalCost) || totalCost < 0) {
            throw new IllegalArgumentException(
                    "El coste total debe ser finito y >= 0; se recibió " + totalCost + ".");
        }
        if (path == null) {
            throw new IllegalArgumentException("El camino del resultado no puede ser null.");
        }
        if (path.stream().anyMatch(node -> node == null || node.isBlank())) {
            throw new IllegalArgumentException("El camino contiene un nodo sin nombre.");
        }
        path = List.copyOf(path);

        if (status == PathStatus.SOLVED) {
            if (path.isEmpty()) {
                throw new IllegalArgumentException("Un resultado SOLVED debe contener al menos un nodo.");
            }
            if (reason != null && reason.isBlank()) {
                throw new IllegalArgumentException("El motivo de un resultado SOLVED no puede estar vacío.");
            }
        } else {
            if (!path.isEmpty() || totalCost != 0.0) {
                throw new IllegalArgumentException("Un resultado NO_PATH debe tener camino vacío y coste 0.");
            }
            if (reason == null || reason.isBlank()) {
                throw new IllegalArgumentException("Un resultado NO_PATH debe explicar el motivo.");
            }
        }
    }

    /** Camino encontrado: motivo ausente, coherente con el JSON de `200 SOLVED`. */
    public static ShortestPathResult solved(List<String> path, double totalCost) {
        return new ShortestPathResult(PathStatus.SOLVED, path, totalCost, null);
    }

    /** Destino inalcanzable: resultado válido (200) con motivo legible. */
    public static ShortestPathResult noPath(String reason) {
        return new ShortestPathResult(PathStatus.NO_PATH, List.of(), 0.0, reason);
    }
}
