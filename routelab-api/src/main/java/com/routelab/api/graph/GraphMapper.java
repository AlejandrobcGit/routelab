package com.routelab.api.graph;

import com.routelab.api.error.ApiErrorResponse;
import com.routelab.engine.graph.Graph;
import com.routelab.engine.graph.InvalidGraphException;
import com.routelab.engine.result.ShortestPathResult;

/**
 * Traducción entre el JSON del contrato y el motor: el grafo viaja en cada petición,
 * por lo que el mapper solo delega la validación en `Graph` y reenvía `details` sin parsearlos.
 */
public final class GraphMapper {

    public Graph toGraph(GraphRequest request) {
        Graph graph = new Graph();
        if (request.nodes() != null) {
            request.nodes().forEach(graph::addNode);
        }
        if (request.edges() != null) {
            request.edges().forEach(edge -> graph.addEdge(edge.from(), edge.to(), edge.weight()));
        }
        return graph;
    }

    public ShortestPathResponse toResponse(ShortestPathResult result) {
        return new ShortestPathResponse(result.status(), result.path(), result.totalCost(), result.reason());
    }

    public ApiErrorResponse toErrorResponse(InvalidGraphException error) {
        return new ApiErrorResponse(error.errorCode().name(), error.reason(), error.details());
    }
}
