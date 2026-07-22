package com.lumina.finance.structure.domain.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.lumina.finance.structure.domain.valueobject.FinancialContextTypeName;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class FinancialContextTypeTest {

    private static final Clock FIXED_CLOCK = Clock.fixed(
        Instant.parse("2026-07-22T12:00:00Z"),
        ZoneOffset.UTC
    );

    @Test
    void shouldCreateActiveFinancialContextType() {
        var id = UUID.randomUUID();
        var name = FinancialContextTypeName.of("Pessoal");

        var type = FinancialContextType.create(id, name, FIXED_CLOCK);

        assertThat(type.id()).isEqualTo(id);
        assertThat(type.name()).isEqualTo(name);
        assertThat(type.status()).isEqualTo(FinancialContextTypeStatus.ACTIVE);
        assertThat(type.createdAt()).isEqualTo(Instant.parse("2026-07-22T12:00:00Z"));
        assertThat(type.updatedAt()).isEqualTo(Instant.parse("2026-07-22T12:00:00Z"));
        assertThat(type.deactivatedAt()).isNull();
        assertThat(type.isActive()).isTrue();
    }

    @Test
    void shouldRejectNullId() {
        var name = FinancialContextTypeName.of("Pessoal");

        assertThatThrownBy(() -> FinancialContextType.create(null, name, FIXED_CLOCK))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessage("Financial context type id is required");
    }

    @Test
    void shouldRejectNullName() {
        var id = UUID.randomUUID();

        assertThatThrownBy(() -> FinancialContextType.create(id, null, FIXED_CLOCK))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessage("Financial context type name is required");
    }

    @Test
    void shouldRejectNullClock() {
        var id = UUID.randomUUID();
        var name = FinancialContextTypeName.of("Pessoal");

        assertThatThrownBy(() -> FinancialContextType.create(id, name, null))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessage("Clock is required");
    }

    @Test
    void shouldDeactivateFinancialContextType() {
        var type = FinancialContextType.create(
            UUID.randomUUID(),
            FinancialContextTypeName.of("Pessoal"),
            FIXED_CLOCK
        );
        var deactivationClock = Clock.fixed(
            Instant.parse("2026-07-23T12:00:00Z"),
            ZoneOffset.UTC
        );

        type.deactivate(deactivationClock);

        assertThat(type.status()).isEqualTo(FinancialContextTypeStatus.INACTIVE);
        assertThat(type.updatedAt()).isEqualTo(Instant.parse("2026-07-23T12:00:00Z"));
        assertThat(type.deactivatedAt()).isEqualTo(Instant.parse("2026-07-23T12:00:00Z"));
        assertThat(type.isActive()).isFalse();
    }

    @Test
    void shouldKeepDeactivationIdempotent() {
        var type = FinancialContextType.create(
            UUID.randomUUID(),
            FinancialContextTypeName.of("Pessoal"),
            FIXED_CLOCK
        );
        var firstClock = Clock.fixed(Instant.parse("2026-07-23T12:00:00Z"), ZoneOffset.UTC);
        var secondClock = Clock.fixed(Instant.parse("2026-07-24T12:00:00Z"), ZoneOffset.UTC);

        type.deactivate(firstClock);
        type.deactivate(secondClock);

        assertThat(type.status()).isEqualTo(FinancialContextTypeStatus.INACTIVE);
        assertThat(type.updatedAt()).isEqualTo(Instant.parse("2026-07-23T12:00:00Z"));
        assertThat(type.deactivatedAt()).isEqualTo(Instant.parse("2026-07-23T12:00:00Z"));
    }
}
