package com.routelab.engine.graph;

import com.routelab.engine.algorithm.DijkstraSolver;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Detalles estructurados de los rechazos (skill `explainable-results`). Cada caso indica
 * exactamente qué debe cambiar la persona que envía el grafo; la API los reenvía tal cual.
 */
class InvalidGraphExceptionDetailsTest {

    @Test
    void addEdge_reportsFromToAndWeight_whenWeightIsNegative() {
        Graph graph = ReferenceGraphsWithNodes.twoNodes();

        // CA-4 calculado a mano: A-B con -3; el detalle incluye los dos extremos y el peso.
        InvalidGraphException error = assertThrows(InvalidGraphException.class,
                () -> graph.addEdge("A", "B", -3));

        assertEquals(Map.of("from", "A", "to", "B", "weight", -3.0), error.details());
    }

    @Test
    void addEdge_reportsFromToAndWeight_whenWeightIsNotFinite() {
        Graph graph = ReferenceGraphsWithNodes.twoNodes();

        // NaN no es un peso válido; se informa del valor rechazado.
        InvalidGraphException error = assertThrows(InvalidGraphException.class,
                () -> graph.addEdge("A", "B", Double.NaN));

        assertEquals(Map.of("from", "A", "to", "B", "weight", Double.NaN), error.details());
    }

    @Test
    void addNode_reportsName_whenNameIsDuplicatedOrBlank() {
        Graph graph = ReferenceGraphsWithNodes.twoNodes();

        assertAll(
                () -> assertEquals(Map.of("name", "A"),
                        assertThrows(InvalidGraphException.class, () -> graph.addNode(" A ")).details()),
                () -> assertEquals(Map.of("name", "   "),
                        assertThrows(InvalidGraphException.class, () -> graph.addNode("   ")).details())
        );
    }

    @Test
    void addEdge_reportsFromAndTo_whenEdgeIsDuplicatedOrSelfLoop() {
        Graph graph = ReferenceGraphsWithNodes.twoNodes();
        graph.addEdge("A", "B", 4);

        // PA-1 y PA-2 cerradas: el detalle identifica la arista, no solo un texto.
        assertAll(
                () -> assertEquals(Map.of("from", "B", "to", "A"),
                        assertThrows(InvalidGraphException.class, () -> graph.addEdge("B", "A", 7)).details()),
                () -> assertEquals(Map.of("from", "A", "to", "A"),
                        assertThrows(InvalidGraphException.class, () -> graph.addEdge("A", "A", 1)).details())
        );
    }

    @Test
    void addEdge_reportsNode_whenEndpointIsUnknown() {
        Graph graph = ReferenceGraphsWithNodes.twoNodes();

        // CA-6 calculado a mano: E no existe; basta el nombre del nodo para corregirlo.
        InvalidGraphException error = assertThrows(InvalidGraphException.class,
                () -> graph.addEdge("A", "E", 2));

        assertEquals(Map.of("node", "E"), error.details());
    }

    @Test
    void shortestPath_reportsNode_whenEndpointIsUnknown() {
        Graph graph = ReferenceGraphsWithNodes.twoNodes();

        // CA-7: el motivo dice si es origen o destino; el detalle da el nombre del nodo.
        assertAll(
                () -> assertEquals(Map.of("node", "Z"),
                        assertThrows(InvalidGraphException.class,
                                () -> new DijkstraSolver().shortestPath(graph, "Z", "B")).details()),
                () -> assertEquals(Map.of("node", "Z"),
                        assertThrows(InvalidGraphException.class,
                                () -> new DijkstraSolver().shortestPath(graph, "A", "Z")).details())
        );
    }

    @Test
    void edge_reportsToAndWeight_whenConstructedDirectlyWithInvalidWeight() {
        // El arco valida su propio peso cuando se construye fuera de Graph.
        assertAll(
                () -> assertEquals(Map.of("to", "B", "weight", -1.0),
                        assertThrows(InvalidGraphException.class, () -> new Edge("B", -1)).details()),
                () -> assertEquals(Map.of("to", "B", "weight", Double.POSITIVE_INFINITY),
                        assertThrows(InvalidGraphException.class,
                                () -> new Edge("B", Double.POSITIVE_INFINITY)).details())
        );
    }

    @Test
    void details_isAnImmutableSnapshot() {
        Map<String, Object> source = new HashMap<>();
        source.put("node", "Z");

        InvalidGraphException error = new InvalidGraphException(GraphErrorCode.UNKNOWN_NODE,
                "El nodo Z no existe.", "Z", source);
        source.put("node", "A");

        assertAll(
                () -> assertEquals(Map.of("node", "Z"), error.details()),
                () -> assertThrows(UnsupportedOperationException.class,
                        () -> error.details().put("otro", "valor"))
        );
    }

    /** Dos nodos sin aristas; caso mínimo para provocar cada rechazo. */
    private static final class ReferenceGraphsWithNodes {
        private static Graph twoNodes() {
            Graph graph = new Graph();
            graph.addNode("A");
            graph.addNode("B");
            return graph;
        }
    }
}
