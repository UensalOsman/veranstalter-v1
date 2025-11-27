package com.acme.veranstalter.entity;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import java.util.stream.Stream;

/// Enum für Tickets. Dazu können auf der Clientseite z.B. Checkboxen realisiert werden.
public enum TicketType {
    /// _Vip_ mit dem internen Wert `V` für z.B. das Mapping in einem JSON-Datensatz.
    VIP("V"),

    /// _Gast_ mit dem internen Wert `G` für z.B. das Mapping in einem JSON-Datensatz.
    NORMAL("N");

    private final String value;

    TicketType(final String value) {
        this.value = value;
    }

    /// Einen enum-Wert als String mit dem internen Wert ausgeben.
    /// Dieser Wert wird durch Jackson in einem JSON-Datensatz verwendet.
    /// [Wiki-Seiten](https://github.com/FasterXML/jackson-databind/wiki)
    ///
    /// @return Interner Wert
    @JsonValue
    public String getValue() {
        return value;
    }

    /// Konvertierung eines Strings in einen Enum-Wert.
    ///
    /// @param value Der String, zu dem ein passender Enum-Wert ermittelt werden soll.
    /// @return Passender Enum-Wert oder null.
    @JsonCreator
    public static TicketType of(final String value) {
        return Stream.of(values())
            .filter(ticket -> ticket.value.equalsIgnoreCase(value))
            .findFirst()
            .orElse(null);
    }
}
