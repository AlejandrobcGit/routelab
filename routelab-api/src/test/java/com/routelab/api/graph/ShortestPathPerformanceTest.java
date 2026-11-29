package com.routelab.api.graph;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.Set;

import tools.jackson.databind.ObjectMapper;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * T12: RNF-2 medido sobre la respuesta HTTP real (parseo del grafo + Dijkstra + serialización).
 * Grafo determinista: semilla fija, 1 000 nodos y 5 000 aristas únicas. La cadena N000→…→N999
 * garantiza que la consulta recorre el algoritmo completo y no termina en NO_PATH.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class ShortestPathPerformanceTest {

    private static final int NODE_COUNT = 1_000;
    private static final int EDGE_COUNT = 5_000;
    private static final long SEED = 20261129L;
    private static final int WARMUP_COUNT = 1;
    private static final int SAMPLE_COUNT = 5;
    private static final double MAX_MEDIAN_MS = 200.0;

    @LocalServerPort
    private int port;

    private final HttpClient client = HttpClient.newHttpClient();
    private final ObjectMapper json = new ObjectMapper();

    @Test
    void shortestPath_respondsWithin200ms_for1000NodesAnd5000Edges() throws Exception {
        Map<String, Object> requestBody = requestBody();
        assertEquals(NODE_COUNT, ((List<?>) requestBody.get("nodes")).size());
        assertEquals(EDGE_COUNT, ((List<?>) requestBody.get("edges")).size());

        HttpRequest request = HttpRequest.newBuilder(uri())
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json.writeValueAsString(requestBody)))
                .build();

        // El arranque del contexto Spring y la primera JIT quedan fuera de la medición (plan 001 §6).
        for (int i = 0; i < WARMUP_COUNT; i++) {
            assertSolved(send(request));
        }

        List<Double> samples = new ArrayList<>();
        for (int i = 0; i < SAMPLE_COUNT; i++) {
            long start = System.nanoTime();
            Response response = send(request);
            double elapsedMs = (System.nanoTime() - start) / 1_000_000.0;
            assertSolved(response);
            samples.add(elapsedMs);
        }

        samples.sort(Double::compareTo);
        double median = samples.get(samples.size() / 2);
        assertTrue(median < MAX_MEDIAN_MS,
                () -> "Mediana " + median + " ms (muestras " + samples + ") supera el límite de "
                        + MAX_MEDIAN_MS + " ms de RNF-2.");
    }

    private Map<String, Object> requestBody() {
        List<String> nodes = new ArrayList<>();
        for (int i = 0; i < NODE_COUNT; i++) {
            nodes.add(nodeName(i));
        }

        List<Map<String, Object>> edges = new ArrayList<>();
        Set<Long> seen = new HashSet<>();
        for (int i = 0; i < NODE_COUNT - 1; i++) {
            addEdge(edges, seen, i, i + 1, 1);
        }
        Random random = new Random(SEED);
        while (edges.size() < EDGE_COUNT) {
            int from = random.nextInt(NODE_COUNT);
            int to = random.nextInt(NODE_COUNT);
            addEdge(edges, seen, from, to, 1 + random.nextInt(10));
        }

        return Map.of("nodes", nodes, "edges", edges, "origin", "N000", "destination", "N999");
    }

    private static void addEdge(List<Map<String, Object>> edges, Set<Long> seen,
                                int from, int to, double weight) {
        if (from == to) {
            return;
        }
        int source = Math.min(from, to);
        int target = Math.max(from, to);
        long key = ((long) source << 32) | (target & 0xFFFF_FFFFL);
        if (!seen.add(key)) {
            return;
        }
        edges.add(Map.of("from", nodeName(source), "to", nodeName(target), "weight", weight));
    }

    private static String nodeName(int index) {
        return String.format(Locale.ROOT, "N%03d", index);
    }

    private URI uri() {
        return URI.create("http://localhost:" + port + "/api/graph/shortest-path");
    }

    private Response send(HttpRequest request) throws Exception {
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        return new Response(response.statusCode(), response.body());
    }

    private void assertSolved(Response response) throws Exception {
        Map<?, ?> body = json.readValue(response.body(), Map.class);
        assertEquals(200, response.status(), response.body());
        assertEquals("SOLVED", body.get("status"), response.body());
        assertTrue(((List<?>) body.get("path")).size() > 1, response.body());
    }

    private record Response(int status, String body) {
    }
}
