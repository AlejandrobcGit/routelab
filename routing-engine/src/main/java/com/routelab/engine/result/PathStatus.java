package com.routelab.engine.result;

/**
 * Estado de una consulta de camino más corto. "Sin camino" es un resultado esperado, no un error.
 */
public enum PathStatus {
    SOLVED,
    NO_PATH
}
