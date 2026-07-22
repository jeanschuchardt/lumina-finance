package com.lumina.finance.structure.domain.valueobject;

import java.util.Locale;

public record FinancialContextTypeName(String value) {

    public FinancialContextTypeName {
        value = normalize(value);
    }

    public static FinancialContextTypeName of(String value) {
        return new FinancialContextTypeName(value);
    }

    public String normalizedKey() {
        return value.toLowerCase(Locale.ROOT);
    }

    private static String normalize(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Financial context type name is required");
        }

        return value.trim().replaceAll("\\s+", " ");
    }
}
