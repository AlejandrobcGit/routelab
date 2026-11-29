package com.routelab.api.graph;

import java.util.List;

/** Cuerpo de `POST /api/graph/shortest-path`: grafo completo más extremos de la consulta. */
public record GraphRequest(List<String> nodes, List<EdgeRequest> edges, String origin, String destination) {
}
