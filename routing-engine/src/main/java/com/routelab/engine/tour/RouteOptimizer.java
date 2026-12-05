package com.routelab.engine.tour;

/**
 * Contrato común de las estrategias del tour. La instancia llega ya validada y superar un
 * límite de la estrategia no lanza excepciones: se representa como un {@link TourResult}
 * con estado {@link TourStatus#REJECTED}.
 */
public interface RouteOptimizer {

    TourStrategy strategy();

    TourResult optimize(TourInstance instance);
}
