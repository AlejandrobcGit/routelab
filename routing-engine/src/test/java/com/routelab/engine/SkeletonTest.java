package com.routelab.engine;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Test de humo de T01: comprueba que el modulo routing-engine compila y ejecuta JUnit con Java 21.
 */
class SkeletonTest {

    @Test
    void engineModuleRunsOnJava21() {
        assertEquals(21, Runtime.version().feature());
    }
}
