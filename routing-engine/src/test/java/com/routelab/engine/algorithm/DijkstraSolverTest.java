package com.routelab.engine.algorithm;

import com.routelab.engine.ReferenceGraphs;
import com.routelab.engine.graph.Graph;
import com.routelab.engine.result.PathStatus;
import com.routelab.engine.result.ShortestPathResult;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

/**
 * T06: CA-1 y RF-8. El caso está resuelto a mano en `docs/algorithms/dijkstra.md` §3.
 * Los casos obligatorios restantes (CA-2, CA-3, CA-9, peso 0, grafo lineal) se cubren en T07.
 */
class DijkstraSolverTest {

    @Test
    void shortestPath_returnsReferenceRouteWithLowestCost() {
        // A-C(2) + C-D(3) = 5, frente a A-B(4) + B-D(7) = 11.
        Graph graph = ReferenceGraphs.reference();

        ShortestPathResult result = new DijkstraSolver().shortestPath(graph, "A", "D");

        assertAll(
                () -> assertEquals(PathStatus.SOLVED, result.status()),
                () -> assertEquals(List.of("A", "C", "D"), result.path()),
                () -> assertEquals(5.0, result.totalCost(), 1e-9),
                () -> assertNull(result.reason())
        );
    }
}
