package com.routelab.engine.graph;

import com.routelab.engine.ReferenceGraphs;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests del modelo (T04): construcción del grafo de referencia y casos límite de la spec §7.
 * Los casos son pequeños y están resueltos a mano; comparten fixture con los tests del solver (T07).
 */
class GraphEdgeCasesTest {

    @Test
    void referenceGraph_buildsFourNodesAndUndirectedArcs() {
        // Grafo de referencia (spec §6): A-B(4), B-D(7), A-C(2), C-D(3).
        // Camino esperado A-C-D con coste 5; aquí solo se comprueba la estructura.
        Graph graph = ReferenceGraphs.reference();

        assertAll(
                () -> assertEquals(Set.of(new Node("A"), new Node("B"), new Node("C"), new Node("D")),
                        graph.nodes()),
                () -> assertEquals(List.of(new Edge("B", 4), new Edge("C", 2)), graph.neighbors("A")),
                () -> assertEquals(List.of(new Edge("A", 4), new Edge("D", 7)), graph.neighbors("B")),
                () -> assertEquals(List.of(new Edge("A", 2), new Edge("D", 3)), graph.neighbors("C")),
                () -> assertEquals(List.of(new Edge("B", 7), new Edge("C", 3)), graph.neighbors("D"))
        );
    }

    @Test
    void emptyGraph_hasNoNodesAndRejectsNeighborQueries() {
        // Caso límite (spec §7): el grafo vacío es válido, pero no tiene nodos que consultar.
        Graph graph = ReferenceGraphs.empty();

        assertAll(
                () -> assertTrue(graph.nodes().isEmpty()),
                () -> assertEquals(GraphErrorCode.UNKNOWN_NODE,
                        assertThrows(InvalidGraphException.class, () -> graph.neighbors("A")).errorCode())
        );
    }

    @Test
    void singleNode_hasNoNeighbors() {
        // Caso límite (spec §7): un único nodo sin aristas; en CA-2 origen = destino será A.
        Graph graph = ReferenceGraphs.singleNode();

        assertAll(
                () -> assertEquals(Set.of(new Node("A")), graph.nodes()),
                () -> assertEquals(List.of(), graph.neighbors("A"))
        );
    }

    @Test
    void disconnectedGraph_hasBothNodesButNoArcs() {
        // CA-3: A y E existen, pero no hay arista entre sus componentes.
        Graph graph = ReferenceGraphs.disconnected();

        assertAll(
                () -> assertEquals(Set.of(new Node("A"), new Node("E")), graph.nodes()),
                () -> assertEquals(List.of(), graph.neighbors("A")),
                () -> assertEquals(List.of(), graph.neighbors("E"))
        );
    }

    @Test
    void decimalWeights_arePreservedInBothArcs() {
        // Caso calculado a mano (spec §7): A-B con peso 2.5 se guarda igual en los dos sentidos.
        Graph graph = ReferenceGraphs.decimalWeights();

        assertAll(
                () -> assertEquals(List.of(new Edge("B", 2.5)), graph.neighbors("A")),
                () -> assertEquals(List.of(new Edge("A", 2.5)), graph.neighbors("B"))
        );
    }

    @Test
    void nameWithSpaces_isTrimmedButInnerSpacesAreKept() {
        // Caso calculado a mano (spec §7): " New York " se normaliza a "New York".
        Graph graph = new Graph();
        graph.addNode(" New York ");
        graph.addNode("B");
        graph.addEdge(" New York ", "B", 1.5);

        assertAll(
                () -> assertEquals(Set.of(new Node("New York"), new Node("B")), graph.nodes()),
                () -> assertEquals(List.of(new Edge("B", 1.5)), graph.neighbors("New York")),
                () -> assertEquals(GraphErrorCode.UNKNOWN_NODE,
                        assertThrows(InvalidGraphException.class,
                                () -> graph.neighbors("NewYork")).errorCode())
        );
    }

    @Test
    void nodes_areReturnedAsImmutableSnapshot() {
        // El modelo no debe permitir mutar su conjunto de nodos desde fuera.
        Set<Node> nodes = ReferenceGraphs.reference().nodes();

        assertThrows(UnsupportedOperationException.class, () -> nodes.add(new Node("Z")));
    }

    @Test
    void addNode_rejectsNullName_withReason() {
        // Caso límite (spec §7): nombre vacío; null también se rechaza con motivo legible.
        Graph graph = new Graph();

        InvalidGraphException error = assertThrows(InvalidGraphException.class, () -> graph.addNode(null));

        assertEquals(GraphErrorCode.EMPTY_NODE_NAME, error.errorCode());
        assertTrue(error.reason().contains("vacío"), error.getMessage());
    }

    @Test
    void addEdge_rejectsDuplicateInSameDirection_withOffendingElement() {
        // PA-1 cerrada: repetir A-B en el mismo sentido también se rechaza.
        Graph graph = ReferenceGraphs.reference();

        InvalidGraphException error = assertThrows(InvalidGraphException.class,
                () -> graph.addEdge("A", "B", 9));

        assertEquals(GraphErrorCode.DUPLICATE_EDGE, error.errorCode());
        assertEquals("A-B", error.offendingElement());
        assertTrue(error.reason().contains("ya existe"), error.getMessage());
    }

    @Test
    void addEdge_rejectsBlankEndpoint_withEmptyNodeNameCode() {
        // Caso límite (spec §7): un extremo vacío no identifica ningún nodo.
        Graph graph = new Graph();
        graph.addNode("A");

        assertAll(
                () -> assertEquals(GraphErrorCode.EMPTY_NODE_NAME,
                        assertThrows(InvalidGraphException.class,
                                () -> graph.addEdge("A", "  ", 1)).errorCode()),
                () -> assertEquals(GraphErrorCode.EMPTY_NODE_NAME,
                        assertThrows(InvalidGraphException.class,
                                () -> graph.addEdge(null, "A", 1)).errorCode())
        );
    }
}
