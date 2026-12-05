package com.routelab.engine.tour;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * Instancia del problema del viajante: un depósito, sus destinos y la matriz de distancias.
 * Se valida al construir (fallo rápido) y queda inmutable.
 */
public final class TourInstance {

    private final String depot;
    private final List<String> destinations;
    private final List<String> names;
    private final double[][] distances;
    private final Map<String, Integer> indexByName;

    private TourInstance(String depot, List<String> destinations, double[][] distances) {
        this.depot = depot;
        this.destinations = List.copyOf(destinations);
        this.distances = distances;

        List<String> allNames = new ArrayList<>(destinations.size() + 1);
        allNames.add(depot);
        allNames.addAll(this.destinations);
        this.names = List.copyOf(allNames);

        Map<String, Integer> indexes = new LinkedHashMap<>();
        for (int i = 0; i < names.size(); i++) {
            indexes.put(names.get(i), i);
        }
        this.indexByName = Map.copyOf(indexes);
    }

    /**
     * Valida las filas del DTO y construye la instancia. El orden de validación es el de
     * `data-model.md`: nombres, forma, celdas, valores, diagonal y simetría.
     */
    public static TourInstance fromRows(String depot, List<String> destinations,
                                        List<List<Double>> rows) {
        String normalizedDepot = requireDepot(depot);
        List<String> normalizedDestinations = requireDestinations(destinations);

        List<String> names = new ArrayList<>(normalizedDestinations.size() + 1);
        names.add(normalizedDepot);
        names.addAll(normalizedDestinations);
        requireUniqueNames(names);

        requireShape(rows, names.size());
        double[][] distances = toDistances(rows, names);

        requireFinite(distances, names);
        requireNonNegative(distances, names);
        requireZeroDiagonal(distances, names);
        requireSymmetric(distances, names);

        return new TourInstance(normalizedDepot, normalizedDestinations, distances);
    }

    public String depot() {
        return depot;
    }

    public List<String> destinations() {
        return destinations;
    }

    public List<String> names() {
        return names;
    }

    /** Distancia entre dos nombres ya normalizados; un nombre ajeno es un error de programación. */
    public double distance(String from, String to) {
        Integer fromIndex = indexByName.get(from);
        if (fromIndex == null) {
            throw new IllegalArgumentException("La instancia no contiene el nodo '" + from + "'.");
        }
        Integer toIndex = indexByName.get(to);
        if (toIndex == null) {
            throw new IllegalArgumentException("La instancia no contiene el nodo '" + to + "'.");
        }
        return distances[fromIndex][toIndex];
    }

    public int destinationCount() {
        return destinations.size();
    }

    private static String requireDepot(String depot) {
        if (depot == null || depot.strip().isEmpty()) {
            throw new InvalidTourException(TourErrorCode.EMPTY_DEPOT,
                    "El depósito está vacío.", "depot", Map.of("field", "depot"));
        }
        return depot.strip();
    }

    private static List<String> requireDestinations(List<String> destinations) {
        Objects.requireNonNull(destinations, "destinations");
        List<String> normalized = new ArrayList<>(destinations.size());
        for (int i = 0; i < destinations.size(); i++) {
            String name = destinations.get(i);
            if (name == null || name.strip().isEmpty()) {
                throw new InvalidTourException(TourErrorCode.EMPTY_DESTINATION_NAME,
                        "El nombre del destino en la posición " + i + " está vacío.",
                        Integer.toString(i), Map.of("index", i));
            }
            normalized.add(name.strip());
        }
        return normalized;
    }

    private static void requireUniqueNames(List<String> names) {
        Set<String> seen = new HashSet<>();
        for (String name : names) {
            if (!seen.add(name)) {
                throw new InvalidTourException(TourErrorCode.DUPLICATE_NAME,
                        "El nombre '" + name + "' está repetido; los nombres deben ser únicos.",
                        name, Map.of("name", name));
            }
        }
    }

    private static void requireShape(List<List<Double>> rows, int size) {
        String expected = size + "x" + size;
        if (rows == null) {
            throw shapeError(expected, "null", null);
        }
        if (rows.size() != size) {
            int width = rows.isEmpty() || rows.get(0) == null ? 0 : rows.get(0).size();
            throw shapeError(expected, rows.size() + "x" + width, null);
        }
        for (int i = 0; i < rows.size(); i++) {
            List<Double> row = rows.get(i);
            if (row == null) {
                throw shapeError(expected, "null", i);
            }
            if (row.size() != size) {
                throw shapeError(expected, size + "x" + row.size(), i);
            }
        }
    }

    private static InvalidTourException shapeError(String expected, String actual, Integer row) {
        Map<String, Object> details = row == null
                ? Map.of("expected", expected, "actual", actual)
                : Map.of("expected", expected, "actual", actual, "row", row);
        String suffix = row == null ? "" : " en la fila " + row;
        return new InvalidTourException(TourErrorCode.DISTANCE_MATRIX_SHAPE,
                "La matriz de distancias debe ser " + expected + "; se recibió " + actual
                        + suffix + ".",
                "distances", details);
    }

    private static double[][] toDistances(List<List<Double>> rows, List<String> names) {
        int size = names.size();
        double[][] distances = new double[size][size];
        for (int i = 0; i < size; i++) {
            List<Double> row = rows.get(i);
            for (int j = 0; j < size; j++) {
                Double value = row.get(j);
                if (value == null) {
                    throw new InvalidTourException(TourErrorCode.MISSING_DISTANCE,
                            "Falta la distancia " + names.get(i) + "-" + names.get(j) + ".",
                            names.get(i) + "-" + names.get(j),
                            Map.of("from", names.get(i), "to", names.get(j)));
                }
                distances[i][j] = value;
            }
        }
        return distances;
    }

    private static void requireFinite(double[][] distances, List<String> names) {
        for (int i = 0; i < names.size(); i++) {
            for (int j = 0; j < names.size(); j++) {
                double value = distances[i][j];
                if (!Double.isFinite(value)) {
                    throw new InvalidTourException(TourErrorCode.INVALID_DISTANCE,
                            "La distancia " + names.get(i) + "-" + names.get(j)
                                    + " no es finita; se recibió " + value + ".",
                            names.get(i) + "-" + names.get(j),
                            Map.of("from", names.get(i), "to", names.get(j),
                                    "distance", String.valueOf(value)));
                }
            }
        }
    }

    private static void requireNonNegative(double[][] distances, List<String> names) {
        for (int i = 0; i < names.size(); i++) {
            for (int j = 0; j < names.size(); j++) {
                double value = distances[i][j];
                if (value < 0) {
                    throw new InvalidTourException(TourErrorCode.NEGATIVE_DISTANCE,
                            "La distancia " + names.get(i) + "-" + names.get(j) + " es "
                                    + value + "; debe ser >= 0.",
                            names.get(i) + "-" + names.get(j),
                            Map.of("from", names.get(i), "to", names.get(j), "distance", value));
                }
            }
        }
    }

    private static void requireZeroDiagonal(double[][] distances, List<String> names) {
        for (int i = 0; i < names.size(); i++) {
            double value = distances[i][i];
            if (value != 0.0) {
                throw new InvalidTourException(TourErrorCode.NON_ZERO_DIAGONAL,
                        "La distancia " + names.get(i) + "-" + names.get(i) + " es " + value
                                + "; la diagonal debe ser 0.",
                        names.get(i), Map.of("node", names.get(i), "distance", value));
            }
        }
    }

    private static void requireSymmetric(double[][] distances, List<String> names) {
        for (int i = 0; i < names.size(); i++) {
            for (int j = i + 1; j < names.size(); j++) {
                double forward = distances[i][j];
                double reverse = distances[j][i];
                if (forward != reverse) {
                    throw new InvalidTourException(TourErrorCode.ASYMMETRIC_DISTANCE,
                            "La distancia " + names.get(i) + "-" + names.get(j) + " es " + forward
                                    + ", pero " + names.get(j) + "-" + names.get(i) + " es "
                                    + reverse + ". La matriz debe ser simétrica.",
                            names.get(i) + "-" + names.get(j),
                            Map.of("from", names.get(i), "to", names.get(j),
                                    "forward", forward, "reverse", reverse));
                }
            }
        }
    }
}
