
package com.acme.veranstalter.service;

import java.io.Serial;

/// Exception, falls die E-Mail-Adresse bereits existiert.
///

public class EmailExistsException extends RuntimeException {
    @Serial
    private static final long serialVersionUID = -1591444778427523090L;

    /// Bereits vorhandene E-Mail-Adresse.
    private final String email;

    /// Konstruktor, falls Veranstaltern mit einer fehlerhaften E-Mail angelegt oder bearbeitet werden sollen.
    ///
    /// @param email Die fehlerhafte E-Mail.
    EmailExistsException(@SuppressWarnings("ParameterHidesMemberVariable") final String email) {
        super("Die E-Mail-Adresse " + email + " existiert bereits");
        this.email = email;
    }

    /// Fehlerhafte E-Mail ermitteln.
    ///
    /// @return Die fehlerhafte E-Mail.
    public String getEmail() {
        return email;
    }
}
