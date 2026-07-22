package com.lumina.finance.structure.domain.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.lumina.finance.structure.domain.valueobject.FiscalDocument;
import com.lumina.finance.structure.domain.valueobject.FinancialContextName;
import com.lumina.finance.structure.domain.valueobject.FinancialContextTypeName;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class FinancialContextTest {

    private static final Clock FIXED_CLOCK = Clock.fixed(
        Instant.parse("2026-07-22T12:00:00Z"),
        ZoneOffset.UTC
    );

    @Test
    void shouldCreateActiveFinancialContext() {
        var id = UUID.randomUUID();
        var name = FinancialContextName.of("Casa");
        var type = activeType("Pessoal");
        var document = FiscalDocument.of("123.456.789-00");

        var context = FinancialContext.create(id, name, type, document, FIXED_CLOCK);

        assertThat(context.id()).isEqualTo(id);
        assertThat(context.name()).isEqualTo(name);
        assertThat(context.type()).isEqualTo(type);
        assertThat(context.document()).isEqualTo(document);
        assertThat(context.status()).isEqualTo(FinancialContextStatus.ACTIVE);
        assertThat(context.createdAt()).isEqualTo(Instant.parse("2026-07-22T12:00:00Z"));
        assertThat(context.updatedAt()).isEqualTo(Instant.parse("2026-07-22T12:00:00Z"));
        assertThat(context.deactivatedAt()).isNull();
        assertThat(context.isActive()).isTrue();
    }

    @Test
    void shouldCreateFinancialContextWithoutDocument() {
        var context = FinancialContext.create(
            UUID.randomUUID(),
            FinancialContextName.of("Rezo"),
            activeType("Empreendimento informal"),
            FiscalDocument.empty(),
            FIXED_CLOCK
        );

        assertThat(context.document().isPresent()).isFalse();
        assertThat(context.isActive()).isTrue();
    }

    @Test
    void shouldRejectNullId() {
        assertThatThrownBy(() -> FinancialContext.create(
            null,
            FinancialContextName.of("Casa"),
            activeType("Pessoal"),
            FiscalDocument.empty(),
            FIXED_CLOCK
        ))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessage("Financial context id is required");
    }

    @Test
    void shouldRejectNullName() {
        assertThatThrownBy(() -> FinancialContext.create(
            UUID.randomUUID(),
            null,
            activeType("Pessoal"),
            FiscalDocument.empty(),
            FIXED_CLOCK
        ))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessage("Financial context name is required");
    }

    @Test
    void shouldRejectNullType() {
        assertThatThrownBy(() -> FinancialContext.create(
            UUID.randomUUID(),
            FinancialContextName.of("Casa"),
            null,
            FiscalDocument.empty(),
            FIXED_CLOCK
        ))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessage("Financial context type is required");
    }

    @Test
    void shouldRejectInactiveType() {
        var type = activeType("Pessoal");
        type.deactivate(FIXED_CLOCK);

        assertThatThrownBy(() -> FinancialContext.create(
            UUID.randomUUID(),
            FinancialContextName.of("Casa"),
            type,
            FiscalDocument.empty(),
            FIXED_CLOCK
        ))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessage("Financial context type must be active");
    }

    @Test
    void shouldTreatNullDocumentAsEmpty() {
        var context = FinancialContext.create(
            UUID.randomUUID(),
            FinancialContextName.of("Casa"),
            activeType("Pessoal"),
            null,
            FIXED_CLOCK
        );

        assertThat(context.document().isPresent()).isFalse();
    }

    @Test
    void shouldRejectNullClock() {
        assertThatThrownBy(() -> FinancialContext.create(
            UUID.randomUUID(),
            FinancialContextName.of("Casa"),
            activeType("Pessoal"),
            FiscalDocument.empty(),
            null
        ))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessage("Clock is required");
    }

    @Test
    void shouldDeactivateFinancialContext() {
        var context = FinancialContext.create(
            UUID.randomUUID(),
            FinancialContextName.of("Rezo"),
            activeType("Empreendimento informal"),
            FiscalDocument.empty(),
            FIXED_CLOCK
        );
        var deactivationClock = Clock.fixed(
            Instant.parse("2026-07-23T12:00:00Z"),
            ZoneOffset.UTC
        );

        context.deactivate(deactivationClock);

        assertThat(context.status()).isEqualTo(FinancialContextStatus.INACTIVE);
        assertThat(context.updatedAt()).isEqualTo(Instant.parse("2026-07-23T12:00:00Z"));
        assertThat(context.deactivatedAt()).isEqualTo(Instant.parse("2026-07-23T12:00:00Z"));
        assertThat(context.isActive()).isFalse();
    }

    @Test
    void shouldKeepDeactivationIdempotent() {
        var context = FinancialContext.create(
            UUID.randomUUID(),
            FinancialContextName.of("Rezo"),
            activeType("Empreendimento informal"),
            FiscalDocument.empty(),
            FIXED_CLOCK
        );
        var firstClock = Clock.fixed(Instant.parse("2026-07-23T12:00:00Z"), ZoneOffset.UTC);
        var secondClock = Clock.fixed(Instant.parse("2026-07-24T12:00:00Z"), ZoneOffset.UTC);

        context.deactivate(firstClock);
        context.deactivate(secondClock);

        assertThat(context.status()).isEqualTo(FinancialContextStatus.INACTIVE);
        assertThat(context.updatedAt()).isEqualTo(Instant.parse("2026-07-23T12:00:00Z"));
        assertThat(context.deactivatedAt()).isEqualTo(Instant.parse("2026-07-23T12:00:00Z"));
    }

    private static FinancialContextType activeType(String name) {
        return FinancialContextType.create(
            UUID.randomUUID(),
            FinancialContextTypeName.of(name),
            FIXED_CLOCK
        );
    }
}
