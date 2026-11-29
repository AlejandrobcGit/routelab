package com.routelab.api.graph;

/** Arista del JSON de entrada (`contracts/api.md`). El peso se valida en el motor. */
public record EdgeRequest(String from, String to, double weight) {
}
