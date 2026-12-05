package com.routelab.engine.tour;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * T03: un tramo es un valor inmutable con dos nombres y una distancia finita >= 0.
 */
class TourLegTest {

    @Test
    void leg_carriesNamesAndDecimalDistance() {
        TourLeg leg = new TourLeg("A", "B", 2.5);

        assertAll(
                () -> assertEquals("A", leg.from()),
                () -> assertEquals("B", leg.to()),
                () -> assertEquals(2.5, leg.distance()));
    }

    @Test
    void leg_rejectsNullOrBlankNames() {
        assertAll(
                () -> assertThrows(IllegalArgumentException.class, () -> new TourLeg(null, "B", 1)),
                () -> assertThrows(IllegalArgumentException.class, () -> new TourLeg("A", null, 1)),
                () -> assertThrows(IllegalArgumentException.class, () -> new TourLeg(" ", "B", 1)),
                () -> assertThrows(IllegalArgumentException.class, () -> new TourLeg("A", "  ", 1)));
    }

    @Test
    void leg_rejectsNegativeAndNonFiniteDistance() {
        assertAll(
                () -> assertThrows(IllegalArgumentException.class, () -> new TourLeg("A", "B", -1)),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> new TourLeg("A", "B", Double.NaN)),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> new TourLeg("A", "B", Double.POSITIVE_INFINITY)));
    }
}
