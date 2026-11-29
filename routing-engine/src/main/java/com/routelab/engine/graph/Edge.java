package com.routelab.engine.graph;

/**
 * Arco interno del grafo no dirigido: destino y peso finito >= 0.
 */
public record Edge(String to, double weight) {

    public Edge {
        to = Node.requireNonBlank(to);
        if (!Double.isFinite(weight)) {
            throw new InvalidGraphException(GraphErrorCode.INVALID_WEIGHT,
                    "El peso de la arista debe ser finito; se recibió " + weight + ".", to);
        }
        if (weight < 0) {
            throw new InvalidGraphException(GraphErrorCode.NEGATIVE_WEIGHT,
                    "El peso " + weight + " es negativo; los pesos deben ser >= 0.", to);
        }
    }
}
