package com.routelab.engine.graph;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Validaciones del modelo (T03). Cada rechazo comprueba código, motivo y elemento ofensor:
 * una persona que vea el fallo debe saber qué cambiar (resultados explicables).
 */
class GraphTest {

    @Test
    void addEdge_rejectsNegativeWeight_withExplanatoryReason() {
        Graph graph = new Graph();
        graph.addNode("A");
        graph.addNode("B");

        // Caso calculado a mano: A-B con peso -3 debe rechazarse (CA-4).
        InvalidGraphException error = assertThrows(InvalidGraphException.class,
                () -> graph.addEdge("A", "B", -3));

        assertEquals(GraphErrorCode.NEGATIVE_WEIGHT, error.errorCode());
        assertEquals("A-B", error.offendingElement());
        assertTrue(error.reason().contains("-3"), error.getMessage());
    }

    @Test
    void addNode_rejectsDuplicatedName_afterTrimming() {
        Graph graph = new Graph();
        graph.addNode("A");

        // Caso calculado a mano: " A " es el mismo nodo que "A" (CA-5).
        InvalidGraphException error = assertThrows(InvalidGraphException.class,
                () -> graph.addNode(" A "));

        assertEquals(GraphErrorCode.DUPLICATE_NODE, error.errorCode());
        assertEquals("A", error.offendingElement());
    }

    @Test
    void addNode_rejectsBlankName_withEmptyNodeNameCode() {
        Graph graph = new Graph();

        // Caso calculado a mano: un nombre con solo espacios no identifica un nodo.
        InvalidGraphException error = assertThrows(InvalidGraphException.class,
                () -> graph.addNode("   "));

        assertEquals(GraphErrorCode.EMPTY_NODE_NAME, error.errorCode());
        assertTrue(error.reason().contains("vacío"), error.getMessage());
    }

    @Test
    void addEdge_rejectsEdgeToUnknownNode() {
        Graph graph = new Graph();
        graph.addNode("A");

        // Caso calculado a mano: E no existe, luego A-E es inválida (CA-6).
        InvalidGraphException error = assertThrows(InvalidGraphException.class,
                () -> graph.addEdge("A", "E", 2));

        assertEquals(GraphErrorCode.UNKNOWN_NODE, error.errorCode());
        assertEquals("E", error.offendingElement());
    }

    @Test
    void addEdge_rejectsNonFiniteWeight() {
        Graph graph = new Graph();
        graph.addNode("A");
        graph.addNode("B");

        // Caso calculado a mano: NaN e infinito no son pesos válidos.
        assertAll(
                () -> assertEquals(GraphErrorCode.INVALID_WEIGHT,
                        assertThrows(InvalidGraphException.class,
                                () -> graph.addEdge("A", "B", Double.NaN)).errorCode()),
                () -> assertEquals(GraphErrorCode.INVALID_WEIGHT,
                        assertThrows(InvalidGraphException.class,
                                () -> graph.addEdge("A", "B", Double.POSITIVE_INFINITY)).errorCode())
        );
    }

    @Test
    void addEdge_rejectsSelfLoop() {
        Graph graph = new Graph();
        graph.addNode("A");

        // PA-2 cerrada: A->A se rechaza con motivo.
        InvalidGraphException error = assertThrows(InvalidGraphException.class,
                () -> graph.addEdge("A", "A", 1));

        assertEquals(GraphErrorCode.SELF_LOOP, error.errorCode());
        assertEquals("A", error.offendingElement());
    }

    @Test
    void addEdge_rejectsDuplicateEdgeInEitherDirection() {
        Graph graph = new Graph();
        graph.addNode("A");
        graph.addNode("B");
        graph.addEdge("A", "B", 4);

        // PA-1 cerrada: la arista ya existe en sentido inverso (grafo no dirigido).
        InvalidGraphException error = assertThrows(InvalidGraphException.class,
                () -> graph.addEdge("B", "A", 7));

        assertEquals(GraphErrorCode.DUPLICATE_EDGE, error.errorCode());
        assertEquals("B-A", error.offendingElement());
    }

    @Test
    void addEdge_acceptsZeroWeightAndCreatesBothArcs() {
        Graph graph = new Graph();
        graph.addNode("A");
        graph.addNode("B");

        // RF-2 y RF-3: peso 0 permitido y dos arcos con el mismo peso.
        graph.addEdge("A", "B", 0);

        assertAll(
                () -> assertEquals(List.of(new Edge("B", 0)), graph.neighbors("A")),
                () -> assertEquals(List.of(new Edge("A", 0)), graph.neighbors("B"))
        );
    }

    @Test
    void neighbors_rejectsUnknownNodeAndReturnsImmutableArcs() {
        Graph graph = new Graph();
        graph.addNode("A");
        graph.addNode("B");
        graph.addEdge("A", "B", 4);

        List<Edge> arcs = graph.neighbors("A");

        assertAll(
                () -> assertEquals(List.of(new Edge("B", 4)), arcs),
                () -> assertThrows(UnsupportedOperationException.class, () -> arcs.add(new Edge("C", 1))),
                () -> assertEquals(GraphErrorCode.UNKNOWN_NODE,
                        assertThrows(InvalidGraphException.class,
                                () -> graph.neighbors("Z")).errorCode())
        );
    }
}
