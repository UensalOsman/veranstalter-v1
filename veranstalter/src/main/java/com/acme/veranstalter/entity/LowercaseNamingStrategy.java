package com.acme.veranstalter.entity;

import org.hibernate.boot.model.naming.Identifier;
import org.hibernate.boot.model.naming.PhysicalNamingStrategy;
import org.hibernate.engine.jdbc.env.spi.JdbcEnvironment;

/// [PhysicalNamingStrategy] für Hibernate mit MySQL, das bei Unix zwischen Groß- und Kleinschreibung unterscheidet.
/// @author [Jürgen Zimmermann](mailto:Juergen.Zimmermann@h-ka.de)
// https://stackoverflow.com/questions/79127160/springboot-jpa-and-mysql-8-issue-with-case-sensitivity#answer-79127363
public class LowercaseNamingStrategy implements PhysicalNamingStrategy {
    /// Default-Konstruktor für Hibernate und MySQL
    public LowercaseNamingStrategy() {
        // Default-Konstruktor für Hibernate und MySQL
    }

    @Override
    public Identifier toPhysicalCatalogName(final Identifier name, final JdbcEnvironment env) {
        return toLowercase(name);
    }

    @Override
    public Identifier toPhysicalSchemaName(final Identifier name, final JdbcEnvironment env) {
        return toLowercase(name);
    }

    @Override
    public Identifier toPhysicalTableName(final Identifier name, final JdbcEnvironment env) {
        return toLowercase(name);
    }

    @Override
    public Identifier toPhysicalSequenceName(final Identifier name, final JdbcEnvironment env) {
        return toLowercase(name);
    }

    @Override
    public Identifier toPhysicalColumnName(final Identifier name, final JdbcEnvironment env) {
        return toLowercase(name);
    }

    @SuppressWarnings({"ModifiedControlVariable", "PMD.AvoidReassigningLoopVariables"})
    private Identifier toLowercase(final Identifier name) {
        if (name == null) {
            return null;
        }
        final var builder = new StringBuilder(name.getText().replace('.', '_'));
        for (int i = 1; i < builder.length() - 1; i++) {
            if (isUnderscoreRequired(builder.charAt(i - 1), builder.charAt(i), builder.charAt(i + 1))) {
                builder.insert(i++, '_'); // NOSONAR
            }
        }
        return new Identifier(builder.toString(), name.isQuoted());
    }

    private boolean isUnderscoreRequired(final char before, final char current, final char after) {
        return Character.isLowerCase(before) && Character.isUpperCase(current) && Character.isLowerCase(after);
    }
}
