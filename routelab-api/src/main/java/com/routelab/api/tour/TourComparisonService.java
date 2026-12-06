package com.routelab.api.tour;

import com.routelab.engine.tour.BruteForceOptimizer;
import com.routelab.engine.tour.NearestNeighborOptimizer;
import com.routelab.engine.tour.NearestNeighborTwoOptOptimizer;
import com.routelab.engine.tour.RouteOptimizer;
import com.routelab.engine.tour.TourInstance;
import com.routelab.engine.tour.TourResult;

import java.util.ArrayList;
import java.util.List;

/**
 * Ejecuta las tres estrategias sobre la misma instancia, en el orden del contrato, y mide el
 * tiempo de cada `optimize` fuera del motor. El resultado del motor sigue siendo determinista;
 * el cronometraje es orientativo (RNF-3, PA-6).
 */
public final class TourComparisonService {

    private final List<RouteOptimizer> optimizers;
    private final TourMapper mapper = new TourMapper();

    public TourComparisonService() {
        this(List.of(new BruteForceOptimizer(), new NearestNeighborOptimizer(),
                new NearestNeighborTwoOptOptimizer()));
    }

    /** Constructor para tests: permite inyectar optimizadores que registran la instancia. */
    TourComparisonService(List<RouteOptimizer> optimizers) {
        this.optimizers = List.copyOf(optimizers);
    }

    public TourResponse compare(TourInstance instance) {
        List<TourResultResponse> results = new ArrayList<>(optimizers.size());
        for (RouteOptimizer optimizer : optimizers) {
            long start = System.nanoTime();
            TourResult result = optimizer.optimize(instance);
            long end = System.nanoTime();
            double elapsedMillis = roundMillis((end - start) / 1_000_000.0);
            results.add(mapper.toResultResponse(result, elapsedMillis));
        }
        return mapper.toResponse(instance.depot(), List.copyOf(results));
    }

    /** Redondeo a microsegundos: 3 decimales de milisegundo (RNF-4). */
    static double roundMillis(double millis) {
        return Math.round(millis * 1_000.0) / 1_000.0;
    }
}
