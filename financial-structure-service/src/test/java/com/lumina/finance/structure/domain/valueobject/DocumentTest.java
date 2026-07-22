package com.lumina.finance.structure.domain.valueobject;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class DocumentTest {

    @Test
    void shouldCreateEmptyDocument() {
        var document = Document.empty();

        assertThat(document.value()).isEmpty();
        assertThat(document.isPresent()).isFalse();
    }

    @Test
    void shouldCreateDocumentWithValue() {
        var document = Document.of("12.345.678/0001-90");

        assertThat(document.value()).contains("12.345.678/0001-90");
        assertThat(document.isPresent()).isTrue();
    }

    @Test
    void shouldNormalizeExtraSpaces() {
        var document = Document.of("  12.345.678/0001-90  ");

        assertThat(document.value()).contains("12.345.678/0001-90");
    }

    @Test
    void shouldTreatNullAsEmpty() {
        var document = Document.of(null);

        assertThat(document.value()).isEmpty();
        assertThat(document.isPresent()).isFalse();
    }

    @Test
    void shouldTreatBlankAsEmpty() {
        var document = Document.of("   ");

        assertThat(document.value()).isEmpty();
        assertThat(document.isPresent()).isFalse();
    }
}
