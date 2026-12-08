package com.routelab.api.tour;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.client.RestTestClient;
import tools.jackson.databind.ObjectMapper;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * T19: el endpoint real (contexto Spring + Tomcat) respeta `contracts/api.md` con `RestTestClient`.
 * Los tests de MockMvc de T17 quedan para el contrato aislado; aquí se comprueba el wiring, el
 * advice, la serialización Jackson y los detalles de cada código de `TourErrorCode`.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class TourIntegrationTest {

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

    /** RNF-4: A-B 1.5, A-C 2.25, A-D 3.75, B-C 0.5, B-D 1.25, C-D 2.5. */
    private static final String DECIMAL_REQUEST = """
            {
              "depot": "A",
              "destinations": ["B", "C", "D"],
              "distances": [
                [0,    1.5,  2.25, 3.75],
                [1.5,  0,    0.5,  1.25],
                [2.25, 0.5,  0,    2.5 ],
                [3.75, 1.25, 2.5,  0   ]
              ]
            }
            """;

    /** CA-11: A-B, A-C y B-C valen 1e308; cualquier recorrido de 3 tramos desborda. */
    private static final String OVERFLOW_REQUEST = """
            {
              "depot": "A",
              "destinations": ["B", "C"],
              "distances": [
                [0,    1e308, 1e308],
                [1e308, 0,    1e308],
                [1e308, 1e308, 0   ]
              ]
            }
            """;

    /** A-B es enorme, el resto 0: el total es finito y la fila debe resolverse. */
    private static final String FINITE_HUGE_REQUEST = """
            {
              "depot": "A",
              "destinations": ["B", "C"],
              "distances": [
                [0,    1e308, 0],
                [1e308, 0,    0],
                [0,    0,     0]
              ]
            }
            """;

    /**
     * CA-11 mixto: NN elige A-B-C-D-A (Infinity); la fuerza bruta encuentra A-B-D-C-A (1e308).
     */
    private static final String MIXED_OVERFLOW_REQUEST = """
            {
              "depot": "A",
              "destinations": ["B", "C", "D"],
              "distances": [
                [0,     0,   0,     1e308],
                [0,     0,   0,     10   ],
                [0,     0,   0,     1e308],
                [1e308, 10,  1e308, 0    ]
              ]
            }
            """;

    @LocalServerPort
    private int port;

    private final ObjectMapper json = new ObjectMapper();
    private RestTestClient client;

    @BeforeEach
    void setUp() {
        client = RestTestClient.bindToServer()
                .baseUrl("http://localhost:" + port)
                .build();
    }

    @Test
    void compare_returnsThreeSolvedRowsForTheReferenceMatrix() {
        // CA-6: una fila por estrategia, en orden, con ruta, distancia y tiempo.
        Map<?, ?> body = post(REFERENCE_REQUEST, 200);
        List<Map<?, ?>> results = results(body);

        assertAll(
                () -> assertEquals("A", body.get("depot")),
                () -> assertEquals(3, results.size()),
                () -> assertEquals(List.of("BRUTE_FORCE", "NEAREST_NEIGHBOR",
                                "NEAREST_NEIGHBOR_TWO_OPT"),
                        strategies(results)),
                () -> results.forEach(TourIntegrationTest::assertReferenceRowIsSolved));
    }

    @Test
    void compare_returnsRejectedBruteForceRowAndSolvedHeuristics() {
        // CA-5: 11 destinos es una petición válida; solo la fuerza bruta se rechaza.
        Map<?, ?> body = post(elevenDestinationsRequest(), 200);
        List<Map<?, ?>> results = results(body);
        Map<?, ?> bruteForce = results.get(0);

        assertAll(
                () -> assertEquals(3, results.size()),
                () -> assertEquals("REJECTED", bruteForce.get("status")),
                () -> assertTrue(bruteForce.containsKey("tour")),
                () -> assertNull(bruteForce.get("tour")),
                () -> assertEquals(0.0, number(bruteForce, "totalDistance")),
                () -> assertEquals(List.of(), bruteForce.get("legs")),
                () -> assertTrue(((String) bruteForce.get("reason")).contains("10"),
                        bruteForce.toString()),
                () -> assertEquals(Map.of("destinations", 11, "limit", 10),
                        bruteForce.get("details")),
                () -> assertEquals("SOLVED", results.get(1).get("status")),
                () -> assertEquals("SOLVED", results.get(2).get("status")));
    }

    @Test
    void compare_returnsBadRequestForEachDomainErrorCode() {
        // CA-9: el handler reenvía código, mensaje y details del motor para los 9 códigos.
        assertError("""
                {"depot":"  ","destinations":[],"distances":[[0]]}
                """, "EMPTY_DEPOT", Map.of("field", "depot"));

        assertError("""
                {"depot":"A","destinations":[" "],"distances":[[0,1],[1,0]]}
                """, "EMPTY_DESTINATION_NAME", Map.of("index", 0));

        assertError("""
                {"depot":"A","destinations":["A"],"distances":[[0,1],[1,0]]}
                """, "DUPLICATE_NAME", Map.of("name", "A"));

        assertError("""
                {"depot":"A","destinations":["B"],"distances":[[0,1],null]}
                """, "DISTANCE_MATRIX_SHAPE",
                Map.of("expected", "2x2", "actual", "null", "row", 1));

        assertError("""
                {"depot":"A","destinations":["B"],"distances":[[0,null],[null,0]]}
                """, "MISSING_DISTANCE", Map.of("from", "A", "to", "B"));

        assertError("""
                {"depot":"A","destinations":["B"],"distances":[[0,1e999],[1e999,0]]}
                """, "INVALID_DISTANCE",
                Map.of("from", "A", "to", "B", "distance", "Infinity"));

        assertError("""
                {"depot":"A","destinations":["B"],"distances":[[0,-1],[-1,0]]}
                """, "NEGATIVE_DISTANCE",
                Map.of("from", "A", "to", "B", "distance", -1.0));

        assertError("""
                {"depot":"A","destinations":["B"],"distances":[[1,10],[10,0]]}
                """, "NON_ZERO_DIAGONAL", Map.of("node", "A", "distance", 1.0));

        assertError("""
                {"depot":"A","destinations":["B"],"distances":[[0,10],[12,0]]}
                """, "ASYMMETRIC_DISTANCE",
                Map.of("from", "A", "to", "B", "forward", 10.0, "reverse", 12.0));
    }

    @Test
    void compare_returnsInvalidRequestForFormErrors() {
        // Cuerpo ausente, malformado, JSON null y campos nulos: error de forma, no de dominio.
        assertError(postWithoutBody(), "INVALID_REQUEST", Map.of("field", "body"));
        assertError(post("{\"depot\":", 400), "INVALID_REQUEST", Map.of("field", "body"));
        assertError(post("null", 400), "INVALID_REQUEST", Map.of("field", "body"));
        assertError(post("""
                {"depot":"A","destinations":null,"distances":[[0]]}
                """, 400), "INVALID_REQUEST", Map.of("field", "destinations"));
        assertError(post("""
                {"depot":"A","destinations":[],"distances":null}
                """, 400), "INVALID_REQUEST", Map.of("field", "distances"));
    }

    @Test
    void compare_keepsDecimalDistancesAndLegsSumToTheTotal() {
        // RNF-4: 7.5 / 8.25 / 7.5 sin truncar a entero y suma de tramos con tolerancia 1e-9.
        Map<?, ?> body = post(DECIMAL_REQUEST, 200);
        List<Map<?, ?>> results = results(body);

        assertAll(
                () -> assertEquals(7.5, number(results.get(0), "totalDistance"), 1e-9),
                () -> assertEquals(8.25, number(results.get(1), "totalDistance"), 1e-9),
                () -> assertEquals(7.5, number(results.get(2), "totalDistance"), 1e-9),
                () -> results.forEach(row -> assertEquals(
                        number(row, "totalDistance"), legsTotal(row), 1e-9)));
    }

    @Test
    void compare_rejectsEachRowWhoseTotalOverflowsWithoutServerError() {
        // CA-11: todas las celdas son finitas (1e308), pero la suma de tres tramos desborda a
        // Infinity. Antes de la corrección se serializaba Infinity y la API devolvía un 500
        // genérico; ahora cada fila se rechaza y la respuesta sigue siendo 200.
        Map<?, ?> body = post(OVERFLOW_REQUEST, 200);
        List<Map<?, ?>> results = results(body);

        assertAll(
                () -> assertEquals(3, results.size()),
                () -> results.forEach(row -> assertAll(
                        () -> assertEquals("REJECTED", row.get("status")),
                        () -> assertTrue(row.containsKey("tour"), row.toString()),
                        () -> assertNull(row.get("tour")),
                        () -> assertEquals(0.0, number(row, "totalDistance")),
                        () -> assertEquals(List.of(), row.get("legs")),
                        () -> assertTrue(((String) row.get("reason"))
                                        .contains("no es representable"),
                                row.toString()),
                        () -> assertEquals(Map.of("total", "Infinity",
                                "limit", Double.MAX_VALUE), row.get("details")))));
    }

    @Test
    void compare_solvesHugeDistancesWhenTheTotalStaysFinite() {
        // El control de CA-11: una celda enorme no se rechaza si la suma sigue siendo finita.
        List<Map<?, ?>> results = results(post(FINITE_HUGE_REQUEST, 200));

        assertAll(
                () -> assertEquals(3, results.size()),
                () -> results.forEach(row -> assertAll(
                        () -> assertEquals("SOLVED", row.get("status")),
                        () -> assertEquals(1e308, number(row, "totalDistance")),
                        () -> assertTrue(Double.isFinite(number(row, "totalDistance"))),
                        () -> assertEquals(number(row, "totalDistance"), legsTotal(row)),
                        () -> assertFalse(row.containsKey("details"), row.toString()))));
    }

    @Test
    void compare_keepsSolvedRowsWhenOnlySomeStrategiesOverflow() {
        // CA-11: la fila afectada se rechaza y las demás siguen disponibles en la misma respuesta.
        Map<?, ?> body = post(MIXED_OVERFLOW_REQUEST, 200);
        List<Map<?, ?>> results = results(body);
        Map<?, ?> bruteForce = results.get(0);

        assertAll(
                () -> assertEquals(3, results.size()),
                () -> assertEquals("SOLVED", bruteForce.get("status")),
                () -> assertEquals("A", ((List<?>) bruteForce.get("tour")).get(0)),
                () -> assertEquals(1e308, number(bruteForce, "totalDistance")),
                () -> assertTrue(Double.isFinite(number(bruteForce, "totalDistance"))),
                () -> assertEquals(number(bruteForce, "totalDistance"),
                        legsTotal(bruteForce)),
                () -> assertFalse(bruteForce.containsKey("reason"), bruteForce.toString()),
                () -> assertFalse(bruteForce.containsKey("details"), bruteForce.toString()),
                () -> results.subList(1, 3).forEach(row -> assertAll(
                        () -> assertEquals("REJECTED", row.get("status")),
                        () -> assertTrue(row.containsKey("tour"), row.toString()),
                        () -> assertNull(row.get("tour")),
                        () -> assertEquals(0.0, number(row, "totalDistance")),
                        () -> assertEquals(List.of(), row.get("legs")),
                        () -> assertTrue(((String) row.get("reason"))
                                        .contains("no es representable"), row.toString()),
                        () -> assertEquals(Map.of("total", "Infinity",
                                "limit", Double.MAX_VALUE), row.get("details")))));
    }

    @Test
    void compare_returnsTheSameTourAndDistanceWhenTheSameRequestIsRepeated() {
        // CA-7 / RNF-1: dos peticiones idénticas devuelven la misma ruta y distancia.
        List<Map<?, ?>> first = results(post(REFERENCE_REQUEST, 200));
        List<Map<?, ?>> second = results(post(REFERENCE_REQUEST, 200));

        assertEquals(3, first.size());
        assertEquals(3, second.size());
        for (int i = 0; i < first.size(); i++) {
            Map<?, ?> expected = first.get(i);
            Map<?, ?> actual = second.get(i);
            assertAll(
                    () -> assertEquals(expected.get("strategy"), actual.get("strategy")),
                    () -> assertEquals(expected.get("tour"), actual.get("tour")),
                    () -> assertEquals(number(expected, "totalDistance"),
                            number(actual, "totalDistance")));
        }
    }

    @Test
    void compare_runsAllStrategiesOnTheSameInstance() {
        // RNF-3: una sola petición produce las tres filas sobre la misma instancia y depósito.
        Map<?, ?> body = post(REFERENCE_REQUEST, 200);
        List<Map<?, ?>> results = results(body);
        String depot = (String) body.get("depot");

        assertAll(
                () -> assertEquals(3, results.size()),
                () -> results.forEach(row -> {
                    List<?> tour = (List<?>) row.get("tour");
                    assertEquals(depot, tour.get(0));
                    assertEquals(depot, tour.get(tour.size() - 1));
                    assertEquals(Set.of("A", "B", "C", "D"), new HashSet<>(tour));
                    assertTrue(row.get("totalDistance") instanceof Number);
                    assertTrue(row.get("elapsedMillis") instanceof Number);
                }));
    }

    private static void assertReferenceRowIsSolved(Map<?, ?> row) {
        double elapsed = number(row, "elapsedMillis");

        assertAll(
                () -> assertEquals("SOLVED", row.get("status")),
                () -> assertEquals(List.of("A", "B", "D", "C", "A"), row.get("tour")),
                () -> assertEquals(80.0, number(row, "totalDistance"), 1e-9),
                () -> assertEquals(4, legs(row).size()),
                () -> assertEquals(number(row, "totalDistance"), legsTotal(row), 1e-9),
                () -> assertTrue(Double.isFinite(elapsed) && elapsed >= 0.0,
                        Double.toString(elapsed)),
                () -> assertFalse(row.containsKey("reason"), row.toString()),
                () -> assertFalse(row.containsKey("details"), row.toString()));
    }

    private void assertError(String payload, String expectedCode, Map<String, Object> expectedDetails) {
        assertError(post(payload, 400), expectedCode, expectedDetails);
    }

    private void assertError(Map<?, ?> body, String expectedCode, Map<String, Object> expectedDetails) {
        assertAll(
                () -> assertEquals(expectedCode, body.get("error")),
                () -> assertEquals(expectedDetails, body.get("details")),
                () -> assertFalse(((String) body.get("message")).isBlank(), body.toString()));
    }

    private Map<?, ?> post(String payload, int expectedStatus) {
        return client.post()
                .uri("/api/tour/compare")
                .contentType(MediaType.APPLICATION_JSON)
                .body(payload)
                .exchange()
                .expectStatus().isEqualTo(expectedStatus)
                .expectBody(Map.class)
                .returnResult()
                .getResponseBody();
    }

    private Map<?, ?> postWithoutBody() {
        return client.post()
                .uri("/api/tour/compare")
                .contentType(MediaType.APPLICATION_JSON)
                .exchange()
                .expectStatus().isEqualTo(400)
                .expectBody(Map.class)
                .returnResult()
                .getResponseBody();
    }

    private String elevenDestinationsRequest() {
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

    private static double number(Map<?, ?> body, String field) {
        return ((Number) body.get(field)).doubleValue();
    }

    private static double legsTotal(Map<?, ?> row) {
        return legs(row).stream()
                .mapToDouble(leg -> ((Number) leg.get("distance")).doubleValue())
                .sum();
    }

    @SuppressWarnings("unchecked")
    private static List<Map<?, ?>> results(Map<?, ?> body) {
        return (List<Map<?, ?>>) body.get("results");
    }

    @SuppressWarnings("unchecked")
    private static List<Map<?, ?>> legs(Map<?, ?> row) {
        return (List<Map<?, ?>>) row.get("legs");
    }

    private static List<?> strategies(List<Map<?, ?>> results) {
        return results.stream().map(row -> row.get("strategy")).toList();
    }
}
