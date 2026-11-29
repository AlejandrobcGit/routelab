package com.routelab.engine.graph;

import java.util.Map;

/**
 * Arco interno del grafo no dirigido: destino y peso finito >= 0.
 */
public record Edge(String to, double weight) {

    public Edge {
        to = Node.requireNonBlank(to);
        validateWeight(to, weight);
    }

    /** El arco construido directamente aún no conoce el otro extremo; informa de `to`. */
    private static void validateWeight(String to, double weight) {
        if (!Double.isFinite(weight)) {
            throw new InvalidGraphException(GraphErrorCode.INVALID_WEIGHT,
                    "El peso de la arista debe ser finito; se recibió " + weight + ".", to,
                    Map.of("to", to, "weight", weight));
        }
        if (weight < 0) {
            throw new InvalidGraphException(GraphErrorCode.NEGATIVE_WEIGHT,
                    "El peso " + weight + " es negativo; los pesos deben ser >= 0.", to,
                    Map.of("to", to, "weight", weight));
        }
    }
}
