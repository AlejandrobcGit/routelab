package com.routelab.api.tour;

import com.routelab.api.error.ApiErrorResponse;
import com.routelab.api.error.InvalidRequestException;
import com.routelab.engine.tour.InvalidTourException;
import com.routelab.engine.tour.Tour;
import com.routelab.engine.tour.TourInstance;
import com.routelab.engine.tour.TourResult;

import java.util.List;

/**
 * Traducción entre el JSON del contrato y el motor. Solo rechaza los nulos de forma que el
 * motor no puede representar; el resto de la validación vive en `TourInstance`.
 */
public final class TourMapper {

    public TourInstance toInstance(TourRequest request) {
        if (request.destinations() == null) {
            throw new InvalidRequestException(
                    "El campo 'destinations' es obligatorio.", "destinations");
        }
        if (request.distances() == null) {
            throw new InvalidRequestException(
                    "El campo 'distances' es obligatorio.", "distances");
        }
        return TourInstance.fromRows(request.depot(), request.destinations(), request.distances());
    }

    /** Fila del contrato para un resultado del motor; el tiempo lo aporta el servicio. */
    public TourResultResponse toResultResponse(TourResult result, double elapsedMillis) {
        Tour tour = result.tour();
        return new TourResultResponse(
                result.strategy(),
                result.status(),
                tour == null ? null : tour.stops(),
                result.totalDistance(),
                elapsedMillis,
                result.legs().stream()
                        .map(leg -> new TourLegResponse(leg.from(), leg.to(), leg.distance()))
                        .toList(),
                result.reason(),
                result.details());
    }

    public TourResponse toResponse(String depot, List<TourResultResponse> results) {
        return new TourResponse(depot, results);
    }

    /** Traduce un fallo de validación del motor al 400 del contrato sin reinterpretar textos. */
    public ApiErrorResponse toErrorResponse(InvalidTourException error) {
        return new ApiErrorResponse(error.errorCode().name(), error.reason(), error.details());
    }
}
