
package com.acme.veranstalter.config;

import org.jspecify.annotations.Nullable;
import org.springframework.aot.hint.RuntimeHints;
import org.springframework.aot.hint.RuntimeHintsRegistrar;

/// Konfigurationsklasse für die Anwendung bzw. den Microservice.
///

public final class ApplicationConfig {
    /// Konstruktor mit _package private_ für _Spring_.
    ApplicationConfig() {
    }

    // https://docs.spring.io/spring-boot/docs/current/reference/htmlsingle/#native-image.advanced.custom-hints
    // https://stackoverflow.com/questions/76287163/...
    // ...how-to-specify-the-location-of-a-keystore-file-with-spring-aot-processing
    /// Registrierung für _GraalVM_:
    /// - `PEM`- und `CRT`-Dateien für TLS
    /// - SQL-Skripte für _Flyway_
    public static class GraalVmHints implements RuntimeHintsRegistrar {
        /// Konstruktor mit _package private_ für _Spring_.
        GraalVmHints() {
        }

        @Override
        public void registerHints(final RuntimeHints hints, @Nullable final ClassLoader classLoader) {
            hints.resources()
                .registerPattern("*.pem")
                .registerPattern("*.crt")
                // https://github.com/spring-projects/spring-boot/issues/31999
                // https://github.com/flyway/flyway/issues/2927
                .registerPattern("*.sql");
        }
    }
}
