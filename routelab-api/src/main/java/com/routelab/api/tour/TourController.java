package com.routelab.api.tour;

import com.routelab.api.error.InvalidRequestException;
import com.routelab.engine.tour.TourInstance;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Endpoint de la Fase 2: la instancia viaja completa en la petición y se comparan siempre las
 * tres estrategias. La validación de dominio la aplica `TourInstance` al construir.
 */
@RestController
@RequestMapping("/api/tour")
public final class TourController {

    private final TourMapper mapper = new TourMapper();
    private final TourComparisonService service = new TourComparisonService();

    @PostMapping("/compare")
    public TourResponse compare(@RequestBody(required = false) TourRequest request) {
        if (request == null) {
            throw new InvalidRequestException("El cuerpo de la petición es obligatorio.", "body");
        }
        TourInstance instance = mapper.toInstance(request);
        return service.compare(instance);
    }
}
