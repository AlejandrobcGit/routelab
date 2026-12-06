package com.routelab.api.tour;

/** Tramo de una ruta: dos paradas consecutivas y su distancia (RF-5). */
public record TourLegResponse(String from, String to, double distance) {
}
