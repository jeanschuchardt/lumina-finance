package com.lumina.finance.structure.domain.valueobject;

import java.util.Optional;

public record FiscalDocument(Optional<String> value) {

    public FiscalDocument {
        value = value == null ? Optional.empty() : value.map(FiscalDocument::normalize);
    }

    public static FiscalDocument empty() {
        return new FiscalDocument(Optional.empty());
    }

    public static FiscalDocument of(String value) {
        if (value == null || value.isBlank()) {
            return empty();
        }

        return new FiscalDocument(Optional.of(value));
    }

    public boolean isPresent() {
        return value.isPresent();
    }

    private static String normalize(String value) {
        return value.trim().replaceAll("\\s+", " ");
    }
}
