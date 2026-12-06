package com.routelab.api.error;

import com.routelab.api.graph.GraphMapper;
import com.routelab.api.tour.TourMapper;
import com.routelab.engine.graph.InvalidGraphException;
import com.routelab.engine.tour.InvalidTourException;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

/**
 * Traduce los fallos a la forma de 400 de `contracts/api.md`: el motor aporta código, motivo y
 * `details`, y la API solo añade `INVALID_REQUEST` para problemas de forma del JSON.
 */
@RestControllerAdvice
public final class ApiExceptionHandler {

    private final GraphMapper mapper = new GraphMapper();
    private final TourMapper tourMapper = new TourMapper();

    @ExceptionHandler(InvalidGraphException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiErrorResponse handleInvalidGraph(InvalidGraphException error) {
        return mapper.toErrorResponse(error);
    }

    @ExceptionHandler(InvalidTourException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiErrorResponse handleInvalidTour(InvalidTourException error) {
        return tourMapper.toErrorResponse(error);
    }

    @ExceptionHandler(InvalidRequestException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiErrorResponse handleInvalidRequest(InvalidRequestException error) {
        return new ApiErrorResponse("INVALID_REQUEST", error.getMessage(), error.details());
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiErrorResponse handleUnreadableBody(HttpMessageNotReadableException error) {
        return new ApiErrorResponse("INVALID_REQUEST",
                "El cuerpo de la petición no es un JSON válido.", Map.of("field", "body"));
    }
}
