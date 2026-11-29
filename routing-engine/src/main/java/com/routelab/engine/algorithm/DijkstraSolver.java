package com.routelab.engine.algorithm;

import com.routelab.engine.graph.Edge;
import com.routelab.engine.graph.Graph;
import com.routelab.engine.graph.GraphErrorCode;
import com.routelab.engine.graph.InvalidGraphException;
import com.routelab.engine.graph.Node;
import com.routelab.engine.result.ShortestPathResult;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Set;

/**
 * Dijkstra propio con `PriorityQueue` y reinserción (RF-8). El desempate es determinista:
 * la cola compara por (distancia, id del nodo) y los vecinos se recorren por id (CA-9),
 * según `docs/algorithms/dijkstra.md`.
 */
public final class DijkstraSolver {

    public ShortestPathResult shortestPath(Graph graph, String origin, String destination) {
        requireEndpoint(graph, origin, "origen");
        requireEndpoint(graph, destination, "destino");

        Map<String, Double> distances = new HashMap<>();
        Map<String, String> previous = new HashMap<>();
        for (Node node : graph.nodes()) {
            distances.put(node.id(), Double.POSITIVE_INFINITY);
        }
        distances.put(origin, 0.0);

        PriorityQueue<PendingNode> queue = new PriorityQueue<>(
                Comparator.comparingDouble(PendingNode::cost).thenComparing(PendingNode::nodeId));
        queue.add(new PendingNode(origin, 0.0));
        Set<String> settled = new HashSet<>();

        while (!queue.isEmpty()) {
            PendingNode current = queue.poll();
            if (Double.compare(current.cost(), distances.get(current.nodeId())) > 0) {
                continue; // entrada obsoleta tras una mejora posterior
            }
            if (!settled.add(current.nodeId())) {
                continue; // ya se fijó su distancia definitiva
            }
            if (current.nodeId().equals(destination)) {
                break; // parada temprana
            }

            List<Edge> arcs = new ArrayList<>(graph.neighbors(current.nodeId()));
            arcs.sort(Comparator.comparing(Edge::to));
            for (Edge arc : arcs) {
                double candidate = current.cost() + arc.weight();
                if (candidate < distances.get(arc.to())) {
                    distances.put(arc.to(), candidate);
                    previous.put(arc.to(), current.nodeId());
                    queue.add(new PendingNode(arc.to(), candidate));
                }
            }
        }

        double totalCost = distances.get(destination);
        if (!Double.isFinite(totalCost)) {
            return ShortestPathResult.noPath("No existe camino entre " + origin + " y " + destination
                    + ": pertenecen a componentes desconectadas.");
        }

        List<String> path = new ArrayList<>();
        for (String at = destination; at != null; at = previous.get(at)) {
            path.add(at);
        }
        Collections.reverse(path);
        return ShortestPathResult.solved(path, totalCost);
    }

    private static void requireEndpoint(Graph graph, String nodeId, String role) {
        String id = Node.requireNonBlank(nodeId);
        boolean exists = graph.nodes().stream().anyMatch(node -> node.id().equals(id));
        if (!exists) {
            throw new InvalidGraphException(GraphErrorCode.UNKNOWN_NODE,
                    "El nodo de " + role + " '" + id + "' no existe en el grafo.", id,
                    Map.of("node", id));
        }
    }

    private record PendingNode(String nodeId, double cost) {
    }
}
