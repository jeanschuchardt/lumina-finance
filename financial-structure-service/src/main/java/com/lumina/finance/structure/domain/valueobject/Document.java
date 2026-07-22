package com.lumina.finance.structure.domain.valueobject;

import java.util.Optional;

public record Document(Optional<String> value) {

    public Document {
        value = value == null ? Optional.empty() : value.map(Document::normalize);
    }

    public static Document empty() {
        return new Document(Optional.empty());
    }

    public static Document of(String value) {
        if (value == null || value.isBlank()) {
            return empty();
        }

        return new Document(Optional.of(value));
    }

    public boolean isPresent() {
        return value.isPresent();
    }

    private static String normalize(String value) {
        return value.trim().replaceAll("\\s+", " ");
    }
}
