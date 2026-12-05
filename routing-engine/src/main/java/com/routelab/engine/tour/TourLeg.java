package com.routelab.engine.tour;

/**
 * Tramo entre dos paradas consecutivas de un recorrido. Los nombres llegan ya normalizados
 * desde `TourInstance`; aquí solo se exige que no estén vacíos.
 */
public record TourLeg(String from, String to, double distance) {

    public TourLeg {
        from = requireName(from, "from");
        to = requireName(to, "to");
        if (!Double.isFinite(distance) || distance < 0) {
            throw new IllegalArgumentException("La distancia del tramo " + from + "-" + to
                    + " debe ser finita y >= 0; se recibió " + distance + ".");
        }
    }

    private static String requireName(String name, String field) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("El campo '" + field + "' del tramo está vacío.");
        }
        return name;
    }
}
