package com.acme.veranstalter.security;

import java.util.stream.Stream;
import org.jspecify.annotations.Nullable;

/// Enum für verfügbare Rollen für das Interface `GrantedAuthority` von _Spring Security_.
public enum RolleType {
    /// Die Rolle ADMIN.
    ADMIN,

    /// Die Rolle USER.
    USER;

    /// Zu einem String die Rolle als Enum ermitteln.
    ///
    /// @param str String einer Rolle
    /// @return Rolle als Enum oder null
    @Nullable
    public static RolleType of(final String str) {
        return Stream.of(values())
            .filter(rolle -> rolle.name().equalsIgnoreCase(str))
            .findFirst()
            .orElse(null);
    }
}
