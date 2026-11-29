package com.routelab.engine.graph;

import java.util.Map;

/**
 * Nodo del grafo. Su identificador es único en el grafo, no vacío y se normaliza con `trim`.
 */
public record Node(String id) {

    public Node {
        id = requireNonBlank(id);
    }

    public static Node of(String name) {
        return new Node(name);
    }

    public static String requireNonBlank(String value) {
        if (value == null || value.isBlank()) {
            String name = value == null ? "" : value;
            throw new InvalidGraphException(GraphErrorCode.EMPTY_NODE_NAME,
                    "El nombre del nodo está vacío.", name, Map.of("name", name));
        }
        return value.trim();
    }
}
