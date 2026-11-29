package com.routelab.engine;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * RNF-1: el motor debe seguir siendo Java puro. La regla se implementa como test para no
 * añadir dependencias de análisis (ArchUnit/Enforcer) no previstas en el plan.
 */
class SpringIndependenceTest {

    private static final List<String> FORBIDDEN_PACKAGES = List.of(
            "org.springframework.",
            "jakarta.persistence."
    );

    @Test
    void engineSourcesDoNotImportSpringOrJpa() {
        Path sourceRoot = Path.of("src", "main", "java");

        assertTrue(Files.isDirectory(sourceRoot),
                () -> "Falta el directorio de fuentes del motor: " + sourceRoot.toAbsolutePath());
        assertTrue(findForbiddenImports(sourceRoot).isEmpty(),
                () -> "routing-engine no debe importar Spring ni JPA:\n"
                        + String.join("\n", findForbiddenImports(sourceRoot)));
    }

    @Test
    void detectorReportsBothForbiddenImports(@TempDir Path tempDir) throws IOException {
        // Caso calculado a mano: dos imports prohibidos en un fichero => dos hallazgos.
        Files.writeString(tempDir.resolve("Forbidden.java"), """
                package com.example;

                import org.springframework.stereotype.Component;
                import jakarta.persistence.Entity;
                """, StandardCharsets.UTF_8);

        List<String> violations = findForbiddenImports(tempDir);

        assertEquals(2, violations.size(), () -> "El detector debe encontrar ambos imports: " + violations);
    }

    @Test
    void detectorIgnoresAllowedImports(@TempDir Path tempDir) throws IOException {
        // Caso calculado a mano: solo imports de JDK => cero hallazgos.
        Files.writeString(tempDir.resolve("Allowed.java"), """
                package com.example;

                import java.util.List;
                """, StandardCharsets.UTF_8);

        assertTrue(findForbiddenImports(tempDir).isEmpty());
    }

    private static List<String> findForbiddenImports(Path sourceRoot) {
        List<String> violations = new ArrayList<>();
        try (Stream<Path> paths = Files.walk(sourceRoot)) {
            List<Path> javaFiles = paths.filter(Files::isRegularFile)
                    .filter(path -> path.getFileName().toString().endsWith(".java"))
                    .toList();
            for (Path file : javaFiles) {
                for (String line : Files.readAllLines(file, StandardCharsets.UTF_8)) {
                    String trimmed = line.stripLeading();
                    if (trimmed.startsWith("import ")
                            && FORBIDDEN_PACKAGES.stream().anyMatch(trimmed::contains)) {
                        violations.add(file + ": " + trimmed);
                    }
                }
            }
        } catch (IOException e) {
            throw new UncheckedIOException("No se pudieron escanear las fuentes del motor", e);
        }
        return violations;
    }
}
