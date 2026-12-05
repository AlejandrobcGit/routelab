package com.routelab.engine.tour;

/**
 * Códigos estables de validación del Tour. Coinciden con `contracts/api.md` para que la API
 * pueda traducirlos a respuestas 400 sin reinterpretar textos. `INVALID_REQUEST` no está aquí:
 * es un error de forma que genera la API.
 */
public enum TourErrorCode {
    EMPTY_DEPOT,
    EMPTY_DESTINATION_NAME,
    DUPLICATE_NAME,
    DISTANCE_MATRIX_SHAPE,
    MISSING_DISTANCE,
    INVALID_DISTANCE,
    NEGATIVE_DISTANCE,
    NON_ZERO_DIAGONAL,
    ASYMMETRIC_DISTANCE
}
