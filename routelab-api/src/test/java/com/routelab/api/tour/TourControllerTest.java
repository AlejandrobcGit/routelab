package com.routelab.api.tour;

import com.routelab.api.error.ApiExceptionHandler;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import tools.jackson.databind.ObjectMapper;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.setup.MockMvcBuilders.standaloneSetup;

/**
 * T17: el endpoint y el handler respetan `contracts/api.md`. Los casos son la matriz de
 * referencia y un rechazo; la cobertura de todos los códigos se deja para T19 (integración).
 */
class TourControllerTest {

    private static final String REFERENCE_REQUEST = """
            {
              "depot": "A",
              "destinations": ["B", "C", "D"],
              "distances": [
                [0,  10, 15, 20],
                [10, 0,  35, 25],
                [15, 35, 0,  30],
                [20, 25, 30, 0 ]
              ]
            }
            """;

    private final ObjectMapper json = new ObjectMapper();
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = standaloneSetup(new TourController())
                .setControllerAdvice(new ApiExceptionHandler())
                .build();
    }

    @Test
    void compare_returnsThreeSolvedRowsForTheReferenceMatrix() throws Exception {
        // CA-6: una fila por estrategia, en orden, con ruta, distancia y tiempo.
        MvcResult response = performPost(REFERENCE_REQUEST);
        Map<?, ?> body = readBody(response);

        assertAll(
                () -> assertEquals(200, response.getResponse().getStatus()),
                () -> assertEquals("A", body.get("depot")),
                () -> assertEquals(3, results(body).size()),
                () -> assertEquals(List.of("BRUTE_FORCE", "NEAREST_NEIGHBOR",
                                "NEAREST_NEIGHBOR_TWO_OPT"),
                        results(body).stream().map(row -> row.get("strategy")).toList()),
                () -> solvedRowIsComplete(results(body).get(0)),
                () -> solvedRowIsComplete(results(body).get(1)),
                () -> solvedRowIsComplete(results(body).get(2)));
    }

    @Test
    void compare_returnsRejectedBruteForceRowAndSolvedHeuristics() throws Exception {
        // CA-5 / PA-4: 11 destinos es una petición válida; solo la fuerza bruta se rechaza.
        MvcResult response = performPost(elevenDestinationsRequest());
        Map<?, ?> body = readBody(response);
        Map<?, ?> bruteForce = results(body).get(0);

        assertAll(
                () -> assertEquals(200, response.getResponse().getStatus()),
                () -> assertEquals(3, results(body).size()),
                () -> assertEquals("REJECTED", bruteForce.get("status")),
                () -> assertNull(bruteForce.get("tour")),
                () -> assertEquals(List.of(), bruteForce.get("legs")),
                () -> assertEquals(Map.of("destinations", 11, "limit", 10),
                        bruteForce.get("details")),
                () -> assertTrue(((String) bruteForce.get("reason")).contains("10")),
                () -> assertEquals("SOLVED", results(body).get(1).get("status")),
                () -> assertEquals("SOLVED", results(body).get(2).get("status")));
    }

    @Test
    void compare_returnsBadRequestWithDomainDetails() throws Exception {
        // CA-9: el handler reenvía el código y los details del motor sin parsearlos.
        MvcResult response = performPost("""
                {"depot":"A","destinations":["B"],"distances":[[0,-1],[-1,0]]}
                """);
        Map<?, ?> body = readBody(response);

        assertAll(
                () -> assertEquals(400, response.getResponse().getStatus()),
                () -> assertEquals("NEGATIVE_DISTANCE", body.get("error")),
                () -> assertEquals(Map.of("from", "A", "to", "B", "distance", -1.0),
                        body.get("details")),
                () -> assertTrue(((String) body.get("message")).contains("A-B"), body.toString()));
    }

    @Test
    void compare_returnsInvalidRequestWhenBodyIsNull() throws Exception {
        // Error de forma, no de dominio, con la misma forma de 400.
        MvcResult response = performPost("null");
        Map<?, ?> body = readBody(response);

        assertAll(
                () -> assertEquals(400, response.getResponse().getStatus()),
                () -> assertEquals("INVALID_REQUEST", body.get("error")),
                () -> assertEquals(Map.of("field", "body"), body.get("details")));
    }

    @Test
    void compare_returnsInvalidRequestWhenDestinationsIsNull() throws Exception {
        // data-model.md paso 2: `destinations: null` se detecta en la frontera de la API.
        MvcResult response = performPost("""
                {"depot":"A","destinations":null,"distances":[[0]]}
                """);
        Map<?, ?> body = readBody(response);

        assertAll(
                () -> assertEquals(400, response.getResponse().getStatus()),
                () -> assertEquals("INVALID_REQUEST", body.get("error")),
                () -> assertEquals(Map.of("field", "destinations"), body.get("details")));
    }

    @Test
    void compare_returnsInvalidRequestWhenJsonIsMalformed() throws Exception {
        // Spring lanza HttpMessageNotReadableException; el handler la traduce al contrato.
        MvcResult response = performPost("{\"depot\":");
        Map<?, ?> body = readBody(response);

        assertAll(
                () -> assertEquals(400, response.getResponse().getStatus()),
                () -> assertEquals("INVALID_REQUEST", body.get("error")),
                () -> assertEquals(Map.of("field", "body"), body.get("details")));
    }

    private boolean solvedRowIsComplete(Map<?, ?> row) {
        double elapsed = ((Number) row.get("elapsedMillis")).doubleValue();
        return "SOLVED".equals(row.get("status"))
                && List.of("A", "B", "D", "C", "A").equals(row.get("tour"))
                && ((Number) row.get("totalDistance")).doubleValue() == 80.0
                && ((List<?>) row.get("legs")).size() == 4
                && Double.isFinite(elapsed) && elapsed >= 0.0
                && !row.containsKey("reason")
                && !row.containsKey("details");
    }

    private String elevenDestinationsRequest() throws Exception {
        int size = 12;
        List<List<Double>> distances = new ArrayList<>();
        for (int i = 0; i < size; i++) {
            List<Double> row = new ArrayList<>();
            for (int j = 0; j < size; j++) {
                row.add(i == j ? 0.0 : 1.0);
            }
            distances.add(row);
        }
        return json.writeValueAsString(Map.of(
                "depot", "A",
                "destinations", List.of("B", "C", "D", "E", "F", "G", "H", "I", "J", "K", "L"),
                "distances", distances));
    }

    @SuppressWarnings("unchecked")
    private static List<Map<?, ?>> results(Map<?, ?> body) {
        return (List<Map<?, ?>>) body.get("results");
    }

    private MvcResult performPost(String content) throws Exception {
        return mockMvc.perform(post("/api/tour/compare")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(content))
                .andReturn();
    }

    private Map<?, ?> readBody(MvcResult response) throws Exception {
        return json.readValue(response.getResponse().getContentAsString(), Map.class);
    }
}
