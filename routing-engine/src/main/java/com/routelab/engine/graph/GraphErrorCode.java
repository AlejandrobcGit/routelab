package com.routelab.engine.graph;

/**
 * Códigos estables de validación del grafo. Coinciden con `contracts/api.md` para que la API
 * pueda traducirlos a respuestas 400 sin reinterpretar textos.
 */
public enum GraphErrorCode {
    EMPTY_NODE_NAME,
    DUPLICATE_NODE,
    UNKNOWN_NODE,
    NEGATIVE_WEIGHT,
    INVALID_WEIGHT,
    DUPLICATE_EDGE,
    SELF_LOOP
}
