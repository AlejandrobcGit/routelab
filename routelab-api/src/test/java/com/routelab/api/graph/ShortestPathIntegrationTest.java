package com.routelab.api.graph;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;
import java.util.Map;

import tools.jackson.databind.ObjectMapper;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * T11: el endpoint real (contexto Spring + contenedor Tomcat) respeta `contracts/api.md`.
 * Casos resueltos a mano en la spec 001 §6; sin MockMvc aislado: aquí se comprueba también
 * el wiring del controlador, el advice y la serialización Jackson.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class ShortestPathIntegrationTest {

    private static final String REFERENCE_REQUEST = """
            {
              "nodes": ["A", "B", "C", "D"],
              "edges": [
                { "from": "A", "to": "B", "weight": 4 },
                { "from": "B", "to": "D", "weight": 7 },
                { "from": "A", "to": "C", "weight": 2 },
                { "from": "C", "to": "D", "weight": 3 }
              ],
              "origin": "A",
              "destination": "D"
            }
            """;

    private static final String COMPLEX_REQUEST = """
            {
              "nodes": ["A", "B", "C", "D", "E", "F", "G"],
              "edges": [
                { "from": "A", "to": "B", "weight": 2.5 },
                { "from": "A", "to": "C", "weight": 2.5 },
                { "from": "B", "to": "C", "weight": 0.5 },
                { "from": "B", "to": "D", "weight": 1.0 },
                { "from": "C", "to": "D", "weight": 1.0 },
                { "from": "D", "to": "E", "weight": 0 },
                { "from": "E", "to": "F", "weight": 3.25 }
              ],
              "origin": "A",
              "destination": "F"
            }
            """;

    @LocalServerPort
    private int port;

    private final HttpClient client = HttpClient.newHttpClient();
    private final ObjectMapper json = new ObjectMapper();

    @Test
    void shortestPath_returnsSolved_forReferenceGraph() throws Exception {
        // CA-1: A-C-D con coste 5; `reason` se omite en SOLVED.
        Response response = post(REFERENCE_REQUEST);
        Map<?, ?> body = body(response);

        assertAll(
                () -> assertEquals(200, response.status()),
                () -> assertEquals("SOLVED", body.get("status")),
                () -> assertEquals(List.of("A", "C", "D"), body.get("path")),
                () -> assertEquals(5.0, ((Number) body.get("totalCost")).doubleValue()),
                () -> assertFalse(body.containsKey("reason"), body.toString())
        );
    }

    @Test
    void shortestPath_returnsNoPath_withReason_forIsolatedDestination() throws Exception {
        // CA-3: sin camino es un 200 válido con motivo legible.
        Response response = post("""
                {"nodes":["A","E"],"edges":[],"origin":"A","destination":"E"}
                """);
        Map<?, ?> body = body(response);

        assertAll(
                () -> assertEquals(200, response.status()),
                () -> assertEquals("NO_PATH", body.get("status")),
                () -> assertEquals(List.of(), body.get("path")),
                () -> assertEquals(0.0, ((Number) body.get("totalCost")).doubleValue()),
                () -> assertTrue(((String) body.get("reason")).contains("E"), body.toString())
        );
    }

    @Test
    void shortestPath_returnsDeterministicRoute_whenTwoPathsTie_withDecimalAndZeroWeights() throws Exception {
        // Empate a 6.75 entre A-B-D-E-F y A-C-D-E-F. La cola ordenada por (distancia, id) extrae
        // B antes que C; desde C, D ya tiene 3.5 vía B y la relajación estricta (<) no cambia el
        // predecesor. D-E pesa 0 y E-F suma 3.25: coste 6.75, igual en cada ejecución (CA-9).
        Response response = post(COMPLEX_REQUEST);
        Map<?, ?> body = body(response);

        assertAll(
                () -> assertEquals(200, response.status()),
                () -> assertEquals("SOLVED", body.get("status")),
                () -> assertEquals(List.of("A", "B", "D", "E", "F"), body.get("path")),
                () -> assertEquals(6.75, ((Number) body.get("totalCost")).doubleValue()),
                () -> assertFalse(body.containsKey("reason"), body.toString())
        );
    }

    @Test
    void shortestPath_returnsNoPath_whenDestinationIsIsolated_inComplexGraph() throws Exception {
        // CA-3: G está aislado en el mismo grafo complejo; 200 con motivo, sin error 500.
        Response response = post(COMPLEX_REQUEST.replace("\"destination\": \"F\"", "\"destination\": \"G\""));
        Map<?, ?> body = body(response);

        assertAll(
                () -> assertEquals(200, response.status()),
                () -> assertEquals("NO_PATH", body.get("status")),
                () -> assertEquals(List.of(), body.get("path")),
                () -> assertEquals(0.0, ((Number) body.get("totalCost")).doubleValue()),
                () -> assertTrue(((String) body.get("reason")).contains("G"), body.toString())
        );
    }

    @Test
    void shortestPath_returns400NegativeWeight() throws Exception {
        // CA-4: el motor reenvía código y details sin que la API reinterprete el texto.
        Response response = post("""
                {"nodes":["A","B"],"edges":[{"from":"A","to":"B","weight":-3}],"origin":"A","destination":"B"}
                """);
        Map<?, ?> body = body(response);

        assertAll(
                () -> assertEquals(400, response.status()),
                () -> assertEquals("NEGATIVE_WEIGHT", body.get("error")),
                () -> assertEquals(Map.of("from", "A", "to", "B", "weight", -3.0), body.get("details")),
                () -> assertTrue(((String) body.get("message")).contains("-3"), body.toString())
        );
    }

    @Test
    void shortestPath_returns400InvalidWeight() throws Exception {
        // `1e999` desborda a infinito en la deserialización del peso.
        Response response = post("""
                {"nodes":["A","B"],"edges":[{"from":"A","to":"B","weight":1e999}],"origin":"A","destination":"B"}
                """);
        Map<?, ?> body = body(response);

        assertAll(
                () -> assertEquals(400, response.status()),
                () -> assertEquals("INVALID_WEIGHT", body.get("error")),
                () -> assertTrue(String.valueOf(details(body).get("weight")).contains("Infinity"), body.toString())
        );
    }

    @Test
    void shortestPath_returns400DuplicateNode() throws Exception {
        // CA-5: nombre repetido.
        Response response = post("""
                {"nodes":["A","A"],"edges":[],"origin":"A","destination":"A"}
                """);
        Map<?, ?> body = body(response);

        assertAll(
                () -> assertEquals(400, response.status()),
                () -> assertEquals("DUPLICATE_NODE", body.get("error")),
                () -> assertEquals(Map.of("name", "A"), body.get("details"))
        );
    }

    @Test
    void shortestPath_returns400UnknownNodeInEdge() throws Exception {
        // CA-6: la arista referencia un nodo que no está en `nodes`.
        Response response = post("""
                {"nodes":["A"],"edges":[{"from":"A","to":"Z","weight":2}],"origin":"A","destination":"A"}
                """);
        Map<?, ?> body = body(response);

        assertAll(
                () -> assertEquals(400, response.status()),
                () -> assertEquals("UNKNOWN_NODE", body.get("error")),
                () -> assertEquals(Map.of("node", "Z"), body.get("details"))
        );
    }

    @Test
    void shortestPath_returns400UnknownOrigin() throws Exception {
        // CA-7: origen inexistente.
        Response response = post(REFERENCE_REQUEST.replace("\"origin\": \"A\"", "\"origin\": \"Z\""));
        Map<?, ?> body = body(response);

        assertAll(
                () -> assertEquals(400, response.status()),
                () -> assertEquals("UNKNOWN_NODE", body.get("error")),
                () -> assertEquals(Map.of("node", "Z"), body.get("details"))
        );
    }

    @Test
    void shortestPath_returns400DuplicateEdge() throws Exception {
        // PA-1: arista repetida, se identifica por sus extremos.
        Response response = post("""
                {"nodes":["A","B"],"edges":[{"from":"A","to":"B","weight":1},{"from":"A","to":"B","weight":2}],"origin":"A","destination":"B"}
                """);
        Map<?, ?> body = body(response);

        assertAll(
                () -> assertEquals(400, response.status()),
                () -> assertEquals("DUPLICATE_EDGE", body.get("error")),
                () -> assertEquals(Map.of("from", "A", "to", "B"), body.get("details"))
        );
    }

    @Test
    void shortestPath_returns400SelfLoop() throws Exception {
        // PA-2: bucle A→A.
        Response response = post("""
                {"nodes":["A"],"edges":[{"from":"A","to":"A","weight":1}],"origin":"A","destination":"A"}
                """);
        Map<?, ?> body = body(response);

        assertAll(
                () -> assertEquals(400, response.status()),
                () -> assertEquals("SELF_LOOP", body.get("error")),
                () -> assertEquals(Map.of("from", "A", "to", "A"), body.get("details"))
        );
    }

    @Test
    void shortestPath_returns400EmptyNodeName() throws Exception {
        // Caso límite de la spec §7: nombre vacío.
        Response response = post("""
                {"nodes":[""],"edges":[],"origin":"","destination":""}
                """);
        Map<?, ?> body = body(response);

        assertAll(
                () -> assertEquals(400, response.status()),
                () -> assertEquals("EMPTY_NODE_NAME", body.get("error")),
                () -> assertEquals(Map.of("name", ""), body.get("details"))
        );
    }

    @Test
    void shortestPath_returns400InvalidRequestForNullBody() throws Exception {
        // Error de forma, no de dominio.
        Response response = post("null");
        Map<?, ?> body = body(response);

        assertAll(
                () -> assertEquals(400, response.status()),
                () -> assertEquals("INVALID_REQUEST", body.get("error")),
                () -> assertEquals(Map.of("field", "body"), body.get("details"))
        );
    }

    @Test
    void shortestPath_returns400InvalidRequestForMalformedJson() throws Exception {
        // HttpMessageNotReadableException se traduce al contrato.
        Response response = post("{\"nodes\":");
        Map<?, ?> body = body(response);

        assertAll(
                () -> assertEquals(400, response.status()),
                () -> assertEquals("INVALID_REQUEST", body.get("error")),
                () -> assertEquals(Map.of("field", "body"), body.get("details"))
        );
    }

    private Response post(String content) throws Exception {
        HttpRequest request = HttpRequest.newBuilder(URI.create("http://localhost:" + port + "/api/graph/shortest-path"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(content))
                .build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        return new Response(response.statusCode(), response.body());
    }

    private Map<?, ?> body(Response response) throws Exception {
        return json.readValue(response.body(), Map.class);
    }

    private Map<?, ?> details(Map<?, ?> body) {
        return (Map<?, ?>) body.get("details");
    }

    private record Response(int status, String body) {
    }
}
