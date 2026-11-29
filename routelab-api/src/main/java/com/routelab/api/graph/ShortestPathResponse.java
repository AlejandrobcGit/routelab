package com.routelab.api.graph;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.routelab.engine.result.PathStatus;

import java.util.List;

/** Respuesta 200 del contrato: `reason` se omite cuando el motor no lo aporta (SOLVED). */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ShortestPathResponse(PathStatus status, List<String> path, double totalCost, String reason) {
}
