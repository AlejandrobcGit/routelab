package com.routelab.api.graph;

import com.routelab.api.error.InvalidRequestException;
import com.routelab.engine.algorithm.DijkstraSolver;
import com.routelab.engine.graph.Graph;
import com.routelab.engine.result.ShortestPathResult;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Endpoint de la Fase 1: el grafo viaja en la petición, sin estado en servidor. */
@RestController
@RequestMapping("/api/graph")
public final class GraphController {

    private final GraphMapper mapper = new GraphMapper();
    private final DijkstraSolver solver = new DijkstraSolver();

    @PostMapping("/shortest-path")
    public ShortestPathResponse shortestPath(@RequestBody(required = false) GraphRequest request) {
        if (request == null) {
            throw new InvalidRequestException("El cuerpo de la petición es obligatorio.", "body");
        }
        Graph graph = mapper.toGraph(request);
        ShortestPathResult result = solver.shortestPath(graph, request.origin(), request.destination());
        return mapper.toResponse(result);
    }
}
