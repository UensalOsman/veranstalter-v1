package com.acme.veranstalter.dev;

import org.springframework.context.annotation.Profile;
import static com.acme.veranstalter.dev.DevConfig.DEV;

/// Konfigurationsklasse für die Anwendung bzw. den Microservice, falls das Profile `dev` aktiviert ist.
@Profile(DEV)
public final class DevConfig implements LogSignatureAlgorithms, Flyway, LogRequestHeaders, K8s {
    /// Konstante für das Spring-Profile `dev`.
    public static final String DEV = "dev";

    /// Privater Konstruktor zur Vermeidung von Instanziierung
    private DevConfig() {
    }
}
