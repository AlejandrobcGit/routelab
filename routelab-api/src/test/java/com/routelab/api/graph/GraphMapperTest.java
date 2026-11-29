package com.routelab.api.graph;

import com.routelab.api.error.ApiErrorResponse;
import com.routelab.engine.graph.Edge;
import com.routelab.engine.graph.Graph;
import com.routelab.engine.graph.InvalidGraphException;
import com.routelab.engine.graph.Node;
import com.routelab.engine.result.ShortestPathResult;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.ObjectMapper;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * T09: el mapper traduce el JSON del contrato (`contracts/api.md`) al motor y viceversa.
 * Los casos son pequeños y están resueltos a mano en la spec 001 §6.
 */
class GraphMapperTest {

    private final GraphMapper mapper = new GraphMapper();
    private final ObjectMapper json = new ObjectMapper();

    @Test
    void toGraph_buildsReferenceGraph_fromContractRequest() {
        // Grafo de referencia (spec §6): A-B(4), B-D(7), A-C(2), C-D(3).
        GraphRequest request = new GraphRequest(
                List.of("A", "B", "C", "D"),
                List.of(new EdgeRequest("A", "B", 4), new EdgeRequest("B", "D", 7),
                        new EdgeRequest("A", "C", 2), new EdgeRequest("C", "D", 3)),
                "A", "D");

        Graph graph = mapper.toGraph(request);

        assertAll(
                () -> assertEquals(4, graph.nodes().size()),
                () -> assertEquals(List.of(new Edge("B", 4), new Edge("C", 2)), graph.neighbors("A")),
                () -> assertEquals(List.of(new Edge("A", 4), new Edge("D", 7)), graph.neighbors("B")),
                () -> assertEquals(List.of(new Edge("A", 2), new Edge("D", 3)), graph.neighbors("C")),
                () -> assertEquals(List.of(new Edge("B", 7), new Edge("C", 3)), graph.neighbors("D"))
        );
    }

    @Test
    void toGraph_trimsNamesBeforeMatchingEndpoints() {
        // Caso límite (spec §7): " A " y "A" son el mismo nodo; el mapper delega en el motor.
        GraphRequest request = new GraphRequest(
                List.of(" A ", "B"), List.of(new EdgeRequest("A", " B ", 2.5)), "A", "B");

        Graph graph = mapper.toGraph(request);

        assertAll(
                () -> assertEquals(java.util.Set.of(new Node("A"), new Node("B")), graph.nodes()),
                () -> assertEquals(List.of(new Edge("B", 2.5)), graph.neighbors("A"))
        );
    }

    @Test
    void toGraph_propagatesValidationWithStructuredDetails() {
        // CA-5: un nombre repetido se rechaza en el motor; el mapper no lo disfraza.
        GraphRequest request = new GraphRequest(List.of("A", "A"), List.of(), "A", "A");

        InvalidGraphException error = assertThrows(InvalidGraphException.class, () -> mapper.toGraph(request));

        assertAll(
                () -> assertEquals(Map.of("name", "A"), error.details()),
                () -> assertTrue(error.reason().contains("A"), error.getMessage())
        );
    }

    @Test
    void toResponse_omitsReason_whenSolved() throws Exception {
        // CA-1 calculado a mano: A-C-D con coste 5; el JSON de 200 no incluye "reason".
        ShortestPathResponse response = mapper.toResponse(
                ShortestPathResult.solved(List.of("A", "C", "D"), 5));

        Map<?, ?> body = readBody(response);

        assertAll(
                () -> assertEquals("SOLVED", body.get("status")),
                () -> assertEquals(List.of("A", "C", "D"), body.get("path")),
                () -> assertEquals(5.0, ((Number) body.get("totalCost")).doubleValue()),
                () -> assertFalse(body.containsKey("reason"), body.toString())
        );
    }

    @Test
    void toResponse_includesReason_whenNoPath() throws Exception {
        // CA-3: sin camino es un 200 válido con motivo obligatorio (contracts/api.md).
        ShortestPathResponse response = mapper.toResponse(ShortestPathResult.noPath(
                "No existe camino entre A y E: pertenecen a componentes desconectadas."));

        Map<?, ?> body = readBody(response);

        assertAll(
                () -> assertEquals("NO_PATH", body.get("status")),
                () -> assertEquals(List.of(), body.get("path")),
                () -> assertEquals(0.0, ((Number) body.get("totalCost")).doubleValue()),
                () -> assertEquals("No existe camino entre A y E: pertenecen a componentes desconectadas.",
                        body.get("reason"))
        );
    }

    @Test
    void toErrorResponse_mapsEngineErrorToContract() throws Exception {
        // CA-4: el 400 lleva código estable, motivo y los datos estructurados del motor.
        Graph graph = mapper.toGraph(new GraphRequest(List.of("A", "B"), List.of(), "A", "B"));
        InvalidGraphException failure = assertThrows(InvalidGraphException.class,
                () -> graph.addEdge("A", "B", -3));

        ApiErrorResponse response = mapper.toErrorResponse(failure);

        Map<?, ?> body = readBody(response);
        assertAll(
                () -> assertEquals("NEGATIVE_WEIGHT", body.get("error")),
                () -> assertTrue(((String) body.get("message")).contains("-3"), body.toString()),
                () -> assertEquals(Map.of("from", "A", "to", "B", "weight", -3.0), body.get("details"))
        );
    }

    private Map<?, ?> readBody(Object response) throws Exception {
        return json.readValue(json.writeValueAsString(response), Map.class);
    }
}
