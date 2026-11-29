package com.routelab.engine.graph;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Grafo no dirigido con validación al construir. Cada arista se guarda como dos arcos para
 * reutilizar el modelo cuando se necesiten grafos dirigidos (plan 001, §3).
 */
public final class Graph {

    private final Map<String, Node> nodes = new LinkedHashMap<>();
    private final Map<String, List<Edge>> adjacency = new LinkedHashMap<>();

    public void addNode(String name) {
        String id = Node.requireNonBlank(name);
        if (nodes.containsKey(id)) {
            throw new InvalidGraphException(GraphErrorCode.DUPLICATE_NODE,
                    "Ya existe un nodo con el nombre '" + id + "'.", id, Map.of("name", id));
        }
        nodes.put(id, Node.of(id));
        adjacency.put(id, new ArrayList<>());
    }

    public void addEdge(String from, String to, double weight) {
        String source = Node.requireNonBlank(from);
        String target = Node.requireNonBlank(to);
        requireExisting(source);
        requireExisting(target);

        String edgeId = source + "-" + target;
        if (source.equals(target)) {
            throw new InvalidGraphException(GraphErrorCode.SELF_LOOP,
                    "La arista " + edgeId + " es un bucle; no se permiten bucles.", source,
                    Map.of("from", source, "to", target));
        }
        if (hasEdge(source, target) || hasEdge(target, source)) {
            throw new InvalidGraphException(GraphErrorCode.DUPLICATE_EDGE,
                    "La arista " + edgeId + " ya existe; no se permiten duplicados.", edgeId,
                    Map.of("from", source, "to", target));
        }

        double validWeight = validatedWeight(source, target, weight);
        adjacency.get(source).add(new Edge(target, validWeight));
        adjacency.get(target).add(new Edge(source, validWeight));
    }

    public List<Edge> neighbors(String nodeId) {
        String id = Node.requireNonBlank(nodeId);
        requireExisting(id);
        return List.copyOf(adjacency.get(id));
    }

    public Set<Node> nodes() {
        return Collections.unmodifiableSet(new LinkedHashSet<>(nodes.values()));
    }

    private void requireExisting(String id) {
        if (!nodes.containsKey(id)) {
            throw new InvalidGraphException(GraphErrorCode.UNKNOWN_NODE,
                    "El nodo '" + id + "' no existe en el grafo.", id, Map.of("node", id));
        }
    }

    private boolean hasEdge(String from, String to) {
        return adjacency.get(from).stream().anyMatch(edge -> edge.to().equals(to));
    }

    private static double validatedWeight(String from, String to, double weight) {
        Map<String, Object> details = Map.of("from", from, "to", to, "weight", weight);
        if (!Double.isFinite(weight)) {
            throw new InvalidGraphException(GraphErrorCode.INVALID_WEIGHT,
                    "La arista " + from + "-" + to + " tiene peso " + weight
                            + "; los pesos deben ser finitos.", from + "-" + to, details);
        }
        if (weight < 0) {
            throw new InvalidGraphException(GraphErrorCode.NEGATIVE_WEIGHT,
                    "La arista " + from + "-" + to + " tiene peso " + weight
                            + ". Los pesos deben ser >= 0.", from + "-" + to, details);
        }
        return weight;
    }
}
