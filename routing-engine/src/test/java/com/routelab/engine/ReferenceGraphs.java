package com.routelab.engine;

import com.routelab.engine.graph.Graph;

/**
 * Grafos pequeños y calculados a mano, compartidos por los tests del modelo (T04) y del solver (T07).
 */
public final class ReferenceGraphs {

    private ReferenceGraphs() {
    }

    /** Grafo de referencia de la spec 001 §6: A-B(4), B-D(7), A-C(2), C-D(3). */
    public static Graph reference() {
        Graph graph = new Graph();
        graph.addNode("A");
        graph.addNode("B");
        graph.addNode("C");
        graph.addNode("D");
        graph.addEdge("A", "B", 4);
        graph.addEdge("B", "D", 7);
        graph.addEdge("A", "C", 2);
        graph.addEdge("C", "D", 3);
        return graph;
    }

    /** Grafo vacío (spec §7). */
    public static Graph empty() {
        return new Graph();
    }

    /** Un único nodo sin aristas (spec §7); base del caso origen = destino (CA-2). */
    public static Graph singleNode() {
        Graph graph = new Graph();
        graph.addNode("A");
        return graph;
    }

    /** Dos componentes desconectadas (CA-3). */
    public static Graph disconnected() {
        Graph graph = new Graph();
        graph.addNode("A");
        graph.addNode("E");
        return graph;
    }

    /** Pesos decimales (spec §7): A-B(2.5). */
    public static Graph decimalWeights() {
        Graph graph = new Graph();
        graph.addNode("A");
        graph.addNode("B");
        graph.addEdge("A", "B", 2.5);
        return graph;
    }

    /** Dos caminos de igual coste A→D (CA-9): A-B-D y A-C-D, ambos con coste 4. */
    public static Graph tied() {
        Graph graph = new Graph();
        graph.addNode("A");
        graph.addNode("B");
        graph.addNode("C");
        graph.addNode("D");
        graph.addEdge("A", "B", 2);
        graph.addEdge("B", "D", 2);
        graph.addEdge("A", "C", 2);
        graph.addEdge("C", "D", 2);
        return graph;
    }

    /** Peso 0 (spec §7): A-B(0) y B-C(2). */
    public static Graph zeroWeight() {
        Graph graph = new Graph();
        graph.addNode("A");
        graph.addNode("B");
        graph.addNode("C");
        graph.addEdge("A", "B", 0);
        graph.addEdge("B", "C", 2);
        return graph;
    }

    /** Grafo lineal (doc §7): A-B(1), B-C(2), C-D(3). */
    public static Graph linear() {
        Graph graph = new Graph();
        graph.addNode("A");
        graph.addNode("B");
        graph.addNode("C");
        graph.addNode("D");
        graph.addEdge("A", "B", 1);
        graph.addEdge("B", "C", 2);
        graph.addEdge("C", "D", 3);
        return graph;
    }
}
