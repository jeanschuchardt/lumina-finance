package com.lumina.finance.structure.domain.valueobject;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

class FinancialContextNameTest {

    @Test
    void shouldCreateFinancialContextName() {
        var name = FinancialContextName.of("Casa");

        assertThat(name.value()).isEqualTo("Casa");
    }

    @Test
    void shouldNormalizeExtraSpaces() {
        var name = FinancialContextName.of("  Casa   Principal  ");

        assertThat(name.value()).isEqualTo("Casa Principal");
    }

    @Test
    void shouldCreateNormalizedKeyForComparison() {
        var name = FinancialContextName.of("  Casa   Principal  ");

        assertThat(name.normalizedKey()).isEqualTo("casa principal");
    }

    @Test
    void shouldRejectNullName() {
        assertThatThrownBy(() -> FinancialContextName.of(null))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessage("Financial context name is required");
    }

    @Test
    void shouldRejectBlankName() {
        assertThatThrownBy(() -> FinancialContextName.of("   "))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessage("Financial context name is required");
    }
}
