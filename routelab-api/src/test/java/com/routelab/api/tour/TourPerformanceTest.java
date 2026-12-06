package com.routelab.api.tour;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.client.RestTestClient;
import tools.jackson.databind.ObjectMapper;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * T20: RNF-2 medido sobre la respuesta HTTP completa (parseo, validación, tres estrategias y
 * serialización). Instancia determinista de 10 destinos con todas las distancias iguales, el
 * peor caso para la fuerza bruta porque ningún candidato se puede descartar.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class TourPerformanceTest {

    private static final int DESTINATION_COUNT = 10;
    private static final int WARMUP_COUNT = 1;
    private static final int SAMPLE_COUNT = 5;
    private static final double MAX_MEDIAN_MS = 2_000.0;

    @LocalServerPort
    private int port;

    private final ObjectMapper json = new ObjectMapper();
    private RestTestClient client;
    private String request;

    @BeforeEach
    void setUp() {
        client = RestTestClient.bindToServer()
                .baseUrl("http://localhost:" + port)
                .build();
        request = requestBody();
    }

    @Test
    void compare_respondsWithin2Seconds_for10Destinations() {
        // El arranque del contexto Spring y la primera JIT quedan fuera de la medición.
        for (int i = 0; i < WARMUP_COUNT; i++) {
            assertBruteForceSolved(post());
        }

        List<Double> samples = new ArrayList<>(SAMPLE_COUNT);
        for (int i = 0; i < SAMPLE_COUNT; i++) {
            long start = System.nanoTime();
            Map<?, ?> body = post();
            double elapsedMs = (System.nanoTime() - start) / 1_000_000.0;
            assertBruteForceSolved(body);
            samples.add(elapsedMs);
        }

        samples.sort(Double::compareTo);
        double median = samples.get(samples.size() / 2);
        assertTrue(median < MAX_MEDIAN_MS,
                () -> "Mediana " + median + " ms (muestras " + samples + ") supera el límite de "
                        + MAX_MEDIAN_MS + " ms de RNF-2.");
    }

    private String requestBody() {
        int size = DESTINATION_COUNT + 1;
        List<String> destinations = new ArrayList<>(DESTINATION_COUNT);
        for (int i = 1; i < size; i++) {
            destinations.add(String.valueOf((char) ('A' + i)));
        }

        List<List<Double>> distances = new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            List<Double> row = new ArrayList<>(size);
            for (int j = 0; j < size; j++) {
                row.add(i == j ? 0.0 : 1.0);
            }
            distances.add(row);
        }

        return json.writeValueAsString(Map.of(
                "depot", "A",
                "destinations", destinations,
                "distances", distances));
    }

    private Map<?, ?> post() {
        return client.post()
                .uri("/api/tour/compare")
                .contentType(MediaType.APPLICATION_JSON)
                .body(request)
                .exchange()
                .expectStatus().isOk()
                .expectBody(Map.class)
                .returnResult()
                .getResponseBody();
    }

    private static void assertBruteForceSolved(Map<?, ?> body) {
        List<?> results = (List<?>) body.get("results");
        Map<?, ?> bruteForce = (Map<?, ?>) results.get(0);
        List<?> tour = (List<?>) bruteForce.get("tour");
        List<?> legs = (List<?>) bruteForce.get("legs");
        double legsTotal = legs.stream()
                .mapToDouble(leg -> ((Number) ((Map<?, ?>) leg).get("distance")).doubleValue())
                .sum();

        assertEquals("BRUTE_FORCE", bruteForce.get("strategy"), body.toString());
        assertEquals("SOLVED", bruteForce.get("status"), body.toString());
        assertEquals(DESTINATION_COUNT + 2, tour.size(), body.toString());
        assertEquals("A", tour.get(0), body.toString());
        assertEquals("A", tour.get(tour.size() - 1), body.toString());
        assertEquals(DESTINATION_COUNT + 1,
                ((Number) bruteForce.get("totalDistance")).doubleValue(), 1e-9, body.toString());
        assertEquals(((Number) bruteForce.get("totalDistance")).doubleValue(), legsTotal, 1e-9,
                body.toString());
    }
}
