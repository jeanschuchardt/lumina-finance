package com.lumina.finance.structure.domain.valueobject;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

class FinancialContextTypeNameTest {

    @Test
    void shouldCreateFinancialContextTypeName() {
        var name = FinancialContextTypeName.of("Pessoal");

        assertThat(name.value()).isEqualTo("Pessoal");
    }

    @Test
    void shouldNormalizeExtraSpaces() {
        var name = FinancialContextTypeName.of("  Empreendimento   informal  ");

        assertThat(name.value()).isEqualTo("Empreendimento informal");
    }

    @Test
    void shouldCreateNormalizedKeyForComparison() {
        var name = FinancialContextTypeName.of("  Empreendimento   Informal  ");

        assertThat(name.normalizedKey()).isEqualTo("empreendimento informal");
    }

    @Test
    void shouldRejectNullName() {
        assertThatThrownBy(() -> FinancialContextTypeName.of(null))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessage("Financial context type name is required");
    }

    @Test
    void shouldRejectBlankName() {
        assertThatThrownBy(() -> FinancialContextTypeName.of("   "))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessage("Financial context type name is required");
    }
}
