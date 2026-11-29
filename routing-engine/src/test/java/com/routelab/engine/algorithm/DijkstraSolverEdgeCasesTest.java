package com.routelab.engine.algorithm;

import com.routelab.engine.ReferenceGraphs;
import com.routelab.engine.graph.Graph;
import com.routelab.engine.graph.GraphErrorCode;
import com.routelab.engine.graph.InvalidGraphException;
import com.routelab.engine.result.PathStatus;
import com.routelab.engine.result.ShortestPathResult;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * T07: casos obligatorios de `routing-tests` para el solver. Cada caso es pequeño y está
 * resuelto a mano; las entradas se comparten con `docs/algorithms/dijkstra.md` §7.
 */
class DijkstraSolverEdgeCasesTest {

    private final DijkstraSolver solver = new DijkstraSolver();

    @Test
    void shortestPath_returnsSingleNode_whenOriginEqualsDestination() {
        // CA-2 calculado a mano: sin aristas que recorrer, [A] con coste 0.
        ShortestPathResult result = solver.shortestPath(ReferenceGraphs.singleNode(), "A", "A");

        assertAll(
                () -> assertEquals(PathStatus.SOLVED, result.status()),
                () -> assertEquals(List.of("A"), result.path()),
                () -> assertEquals(0.0, result.totalCost(), 1e-9)
        );
    }

    @Test
    void shortestPath_returnsNoPathWithReason_whenDestinationIsIsolated() {
        // CA-3 calculado a mano: A y E están en componentes distintas, sin camino (200, no 500).
        ShortestPathResult result = solver.shortestPath(ReferenceGraphs.disconnected(), "A", "E");

        assertAll(
                () -> assertEquals(PathStatus.NO_PATH, result.status()),
                () -> assertTrue(result.path().isEmpty()),
                () -> assertEquals(0.0, result.totalCost(), 1e-9),
                () -> assertNotNull(result.reason()),
                () -> assertTrue(result.reason().contains("A") && result.reason().contains("E"),
                        result.reason())
        );
    }

    @Test
    void shortestPath_isDeterministic_whenCostsTie() {
        // CA-9: A-B(2)+B-D(2) y A-C(2)+C-D(2) empatan a 4; gana B por orden alfabético (doc §7).
        Graph graph = ReferenceGraphs.tied();

        ShortestPathResult first = solver.shortestPath(graph, "A", "D");
        ShortestPathResult second = solver.shortestPath(graph, "A", "D");

        assertAll(
                () -> assertEquals(PathStatus.SOLVED, first.status()),
                () -> assertEquals(List.of("A", "B", "D"), first.path()),
                () -> assertEquals(4.0, first.totalCost(), 1e-9),
                () -> assertEquals(first, second)
        );
    }

    @Test
    void shortestPath_acceptsZeroWeightEdge() {
        // Peso 0 permitido (spec §7): A-B(0) + B-C(2) = 2.
        ShortestPathResult result = solver.shortestPath(ReferenceGraphs.zeroWeight(), "A", "C");

        assertAll(
                () -> assertEquals(List.of("A", "B", "C"), result.path()),
                () -> assertEquals(2.0, result.totalCost(), 1e-9)
        );
    }

    @Test
    void shortestPath_returnsOnlyPath_whenGraphIsLinear() {
        // Grafo lineal (doc §7): A-B(1) + B-C(2) + C-D(3) = 6, único camino posible.
        ShortestPathResult result = solver.shortestPath(ReferenceGraphs.linear(), "A", "D");

        assertAll(
                () -> assertEquals(List.of("A", "B", "C", "D"), result.path()),
                () -> assertEquals(6.0, result.totalCost(), 1e-9)
        );
    }

    @Test
    void shortestPath_preservesDecimalWeights() {
        // Pesos decimales (spec §7): A-B(2.5), coste exacto 2.5.
        ShortestPathResult result = solver.shortestPath(ReferenceGraphs.decimalWeights(), "A", "B");

        assertAll(
                () -> assertEquals(List.of("A", "B"), result.path()),
                () -> assertEquals(2.5, result.totalCost(), 1e-9)
        );
    }

    @Test
    void shortestPath_rejectsUnknownEndpoint_withExplanation() {
        // Datos inválidos (routing-tests): el rechazo indica si falla el origen o el destino.
        Graph graph = ReferenceGraphs.reference();

        assertAll(
                () -> {
                    InvalidGraphException error = assertThrows(InvalidGraphException.class,
                            () -> solver.shortestPath(graph, "Z", "D"));
                    assertEquals(GraphErrorCode.UNKNOWN_NODE, error.errorCode());
                    assertEquals("Z", error.offendingElement());
                    assertTrue(error.reason().contains("origen"), error.getMessage());
                },
                () -> {
                    InvalidGraphException error = assertThrows(InvalidGraphException.class,
                            () -> solver.shortestPath(graph, "A", "Z"));
                    assertEquals(GraphErrorCode.UNKNOWN_NODE, error.errorCode());
                    assertEquals("Z", error.offendingElement());
                    assertTrue(error.reason().contains("destino"), error.getMessage());
                }
        );
    }

    @Test
    void shortestPath_rejectsBlankOrNullEndpoint_withEmptyNodeName() {
        // CA-7 calculado a mano: un extremo ausente o vacío no identifica un nodo. Antes del arreglo
        // un `null` llegaba a Map.of y terminaba en 500; ahora es un rechazo de dominio con código.
        Graph graph = ReferenceGraphs.reference();

        assertAll(
                () -> {
                    InvalidGraphException error = assertThrows(InvalidGraphException.class,
                            () -> solver.shortestPath(graph, null, "D"));
                    assertEquals(GraphErrorCode.EMPTY_NODE_NAME, error.errorCode());
                    assertEquals(Map.of("name", ""), error.details());
                },
                () -> {
                    InvalidGraphException error = assertThrows(InvalidGraphException.class,
                            () -> solver.shortestPath(graph, "A", "  "));
                    assertEquals(GraphErrorCode.EMPTY_NODE_NAME, error.errorCode());
                    assertEquals(Map.of("name", "  "), error.details());
                }
        );
    }

    @Test
    void shortestPath_rejectsEmptyGraph_withUnknownNode() {
        // Grafo vacío (spec §7): no hay nodos de origen posible; rechazo explicativo.
        InvalidGraphException error = assertThrows(InvalidGraphException.class,
                () -> solver.shortestPath(ReferenceGraphs.empty(), "A", "D"));

        assertEquals(GraphErrorCode.UNKNOWN_NODE, error.errorCode());
        assertEquals("A", error.offendingElement());
    }
}
