package com.routelab.engine.tour;

/**
 * Estado de un resultado del comparador de recorridos. `REJECTED` es un rechazo explicable de
 * una estrategia (por ejemplo, superar el límite de la fuerza bruta), no un error de entrada.
 */
public enum TourStatus {
    SOLVED,
    REJECTED
}
