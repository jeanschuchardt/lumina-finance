package com.lumina.finance.structure.domain.valueobject;

import java.util.Locale;

public record FinancialContextName(String value) {

    public FinancialContextName {
        value = normalize(value);
    }

    public static FinancialContextName of(String value) {
        return new FinancialContextName(value);
    }

    public String normalizedKey() {
        return value.toLowerCase(Locale.ROOT);
    }

    private static String normalize(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Financial context name is required");
        }

        return value.trim().replaceAll("\\s+", " ");
    }
}
