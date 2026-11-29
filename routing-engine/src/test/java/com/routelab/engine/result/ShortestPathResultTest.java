package com.routelab.engine.result;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Resultado del camino (T05): RF-4 (ruta + coste) y RF-5 (sin camino con motivo).
 * Cada caso está resuelto a mano y comprueba la forma que después exige el contrato HTTP.
 */
class ShortestPathResultTest {

    @Test
    void solved_carriesReferencePathAndCost() {
        // CA-1 calculado a mano: A-C-D cuesta 2 + 3 = 5.
        ShortestPathResult result = ShortestPathResult.solved(List.of("A", "C", "D"), 5);

        assertAll(
                () -> assertEquals(PathStatus.SOLVED, result.status()),
                () -> assertEquals(List.of("A", "C", "D"), result.path()),
                () -> assertEquals(5.0, result.totalCost(), 1e-9),
                () -> assertNull(result.reason())
        );
    }

    @Test
    void solved_acceptsSingleNodeWithZeroCost() {
        // CA-2: origen = destino devuelve [A] con coste 0 (decisión de la spec corregida).
        ShortestPathResult result = ShortestPathResult.solved(List.of("A"), 0);

        assertAll(
                () -> assertEquals(PathStatus.SOLVED, result.status()),
                () -> assertEquals(List.of("A"), result.path()),
                () -> assertEquals(0.0, result.totalCost(), 1e-9)
        );
    }

    @Test
    void noPath_hasEmptyPathZeroCostAndExplanatoryReason() {
        // CA-3 calculado a mano: A y E están desconectados, motivo legible y sin excepción.
        String reason = "No existe camino entre A y E: pertenecen a componentes desconectadas.";

        ShortestPathResult result = ShortestPathResult.noPath(reason);

        assertAll(
                () -> assertEquals(PathStatus.NO_PATH, result.status()),
                () -> assertTrue(result.path().isEmpty()),
                () -> assertEquals(0.0, result.totalCost(), 1e-9),
                () -> assertEquals(reason, result.reason())
        );
    }

    @Test
    void noPath_rejectsNullOrBlankReason() {
        // RF-5: sin motivo no se cumple el resultado explicable.
        assertAll(
                () -> assertThrows(IllegalArgumentException.class, () -> ShortestPathResult.noPath(null)),
                () -> assertThrows(IllegalArgumentException.class, () -> ShortestPathResult.noPath("   "))
        );
    }

    @Test
    void solved_rejectsEmptyPath() {
        // Un SOLVED sin nodos no describe ningún camino; CA-2 exige al menos [A].
        assertThrows(IllegalArgumentException.class, () -> ShortestPathResult.solved(List.of(), 0));
    }

    @Test
    void solved_rejectsNegativeAndNonFiniteCost() {
        // Invariante del modelo: coste finito y >= 0, igual que el peso de las aristas.
        assertAll(
                () -> assertThrows(IllegalArgumentException.class,
                        () -> ShortestPathResult.solved(List.of("A"), -1)),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> ShortestPathResult.solved(List.of("A"), Double.NaN)),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> ShortestPathResult.solved(List.of("A"), Double.POSITIVE_INFINITY))
        );
    }

    @Test
    void solved_returnsImmutablePathSnapshot() {
        // El motor no debe exponer una lista que el llamador pueda cambiar después.
        List<String> input = new ArrayList<>(List.of("A", "C", "D"));
        ShortestPathResult result = ShortestPathResult.solved(input, 5);
        input.add("E");

        assertAll(
                () -> assertEquals(List.of("A", "C", "D"), result.path()),
                () -> assertThrows(UnsupportedOperationException.class, () -> result.path().add("E"))
        );
    }

    @Test
    void constructor_rejectsNoPathWithPathOrCost() {
        // Invariante: NO_PATH siempre con camino vacío y coste 0.
        assertAll(
                () -> assertThrows(IllegalArgumentException.class,
                        () -> new ShortestPathResult(PathStatus.NO_PATH, List.of("A"), 0, "motivo")),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> new ShortestPathResult(PathStatus.NO_PATH, List.of(), 5, "motivo"))
        );
    }
}
