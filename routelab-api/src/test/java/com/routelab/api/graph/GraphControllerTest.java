package com.routelab.api.graph;

import com.routelab.api.error.ApiExceptionHandler;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import tools.jackson.databind.ObjectMapper;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.setup.MockMvcBuilders.standaloneSetup;

/**
 * T10: el endpoint y el handler respetan `contracts/api.md`. Casos pequeños resueltos a mano
 * en la spec 001 §6; la cobertura completa de los 7 códigos se deja para T11 (integración).
 */
class GraphControllerTest {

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

    private final ObjectMapper json = new ObjectMapper();
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = standaloneSetup(new GraphController())
                .setControllerAdvice(new ApiExceptionHandler())
                .build();
    }

    @Test
    void shortestPath_returnsSolvedResult_forReferenceGraph() throws Exception {
        // CA-1 calculado a mano: A-C-D con coste 5; 200 y sin "reason".
        MvcResult response = performPost(REFERENCE_REQUEST);
        Map<?, ?> body = readBody(response);

        assertAll(
                () -> assertEquals(200, response.getResponse().getStatus()),
                () -> assertEquals("SOLVED", body.get("status")),
                () -> assertEquals(List.of("A", "C", "D"), body.get("path")),
                () -> assertEquals(5.0, ((Number) body.get("totalCost")).doubleValue()),
                () -> assertFalse(body.containsKey("reason"), body.toString())
        );
    }

    @Test
    void shortestPath_returnsNoPathWithReason_whenDestinationIsIsolated() throws Exception {
        // CA-3: sin camino es un 200 válido con motivo legible.
        MvcResult response = performPost("""
                {"nodes":["A","E"],"edges":[],"origin":"A","destination":"E"}
                """);
        Map<?, ?> body = readBody(response);

        assertAll(
                () -> assertEquals(200, response.getResponse().getStatus()),
                () -> assertEquals("NO_PATH", body.get("status")),
                () -> assertEquals(List.of(), body.get("path")),
                () -> assertTrue(((String) body.get("reason")).contains("E"), body.toString())
        );
    }

    @Test
    void shortestPath_returnsBadRequest_whenOriginIsUnknown() throws Exception {
        // CA-7: el origen Z no está en el grafo; 400 con código UNKNOWN_NODE y details.
        MvcResult response = performPost(REFERENCE_REQUEST.replace("\"origin\": \"A\"", "\"origin\": \"Z\""));
        Map<?, ?> body = readBody(response);

        assertAll(
                () -> assertEquals(400, response.getResponse().getStatus()),
                () -> assertEquals("UNKNOWN_NODE", body.get("error")),
                () -> assertEquals(Map.of("node", "Z"), body.get("details")),
                () -> assertTrue(((String) body.get("message")).contains("origen"), body.toString())
        );
    }

    @Test
    void shortestPath_returnsBadRequest_whenDestinationIsUnknown() throws Exception {
        // CA-7: mismo criterio para el destino.
        MvcResult response = performPost(REFERENCE_REQUEST.replace("\"destination\": \"D\"", "\"destination\": \"Z\""));
        Map<?, ?> body = readBody(response);

        assertAll(
                () -> assertEquals(400, response.getResponse().getStatus()),
                () -> assertEquals("UNKNOWN_NODE", body.get("error")),
                () -> assertEquals(Map.of("node", "Z"), body.get("details")),
                () -> assertTrue(((String) body.get("message")).contains("destino"), body.toString())
        );
    }

    @Test
    void shortestPath_returnsBadRequest_whenEndpointIsMissing() throws Exception {
        // CA-7: sin "origin" el motor rechaza EMPTY_NODE_NAME en vez de terminar en 500.
        MvcResult response = performPost("""
                {"nodes":["A","B"],"edges":[],"destination":"B"}
                """);
        Map<?, ?> body = readBody(response);

        assertAll(
                () -> assertEquals(400, response.getResponse().getStatus()),
                () -> assertEquals("EMPTY_NODE_NAME", body.get("error")),
                () -> assertEquals(Map.of("name", ""), body.get("details"))
        );
    }

    @Test
    void shortestPath_returnsBadRequest_whenWeightIsNegative() throws Exception {
        // CA-4: el handler reenvía el código de dominio y los details del motor sin parsearlos.
        MvcResult response = performPost("""
                {"nodes":["A","B"],"edges":[{"from":"A","to":"B","weight":-3}],"origin":"A","destination":"B"}
                """);
        Map<?, ?> body = readBody(response);

        assertAll(
                () -> assertEquals(400, response.getResponse().getStatus()),
                () -> assertEquals("NEGATIVE_WEIGHT", body.get("error")),
                () -> assertEquals(Map.of("from", "A", "to", "B", "weight", -3.0), body.get("details"))
        );
    }

    @Test
    void shortestPath_returnsInvalidRequest_whenBodyIsNull() throws Exception {
        // Error de forma, no de dominio: INVALID_REQUEST con la misma forma de 400.
        MvcResult response = performPost("null");
        Map<?, ?> body = readBody(response);

        assertAll(
                () -> assertEquals(400, response.getResponse().getStatus()),
                () -> assertEquals("INVALID_REQUEST", body.get("error")),
                () -> assertEquals(Map.of("field", "body"), body.get("details"))
        );
    }

    @Test
    void shortestPath_returnsInvalidRequest_whenJsonIsMalformed() throws Exception {
        // Spring lanza HttpMessageNotReadableException; el handler la traduce al contrato.
        MvcResult response = performPost("{\"nodes\":");
        Map<?, ?> body = readBody(response);

        assertAll(
                () -> assertEquals(400, response.getResponse().getStatus()),
                () -> assertEquals("INVALID_REQUEST", body.get("error")),
                () -> assertEquals(Map.of("field", "body"), body.get("details"))
        );
    }

    private MvcResult performPost(String content) throws Exception {
        return mockMvc.perform(post("/api/graph/shortest-path")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(content))
                .andReturn();
    }

    private Map<?, ?> readBody(MvcResult response) throws Exception {
        return json.readValue(response.getResponse().getContentAsString(), Map.class);
    }
}
