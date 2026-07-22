package com.lumina.finance.structure.domain.model;

import com.lumina.finance.structure.domain.valueobject.FiscalDocument;
import com.lumina.finance.structure.domain.valueobject.FinancialContextName;
import java.time.Clock;
import java.time.Instant;
import java.util.UUID;

public final class FinancialContext {

    private final UUID id;
    private final FinancialContextName name;
    private final FinancialContextType type;
    private final FiscalDocument document;
    private FinancialContextStatus status;
    private final Instant createdAt;
    private Instant updatedAt;
    private Instant deactivatedAt;

    private FinancialContext(
        UUID id,
        FinancialContextName name,
        FinancialContextType type,
        FiscalDocument document,
        FinancialContextStatus status,
        Instant createdAt,
        Instant updatedAt,
        Instant deactivatedAt
    ) {
        this.id = id;
        this.name = name;
        this.type = type;
        this.document = document;
        this.status = status;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.deactivatedAt = deactivatedAt;
    }

    public static FinancialContext create(
        UUID id,
        FinancialContextName name,
        FinancialContextType type,
        FiscalDocument document,
        Clock clock
    ) {
        if (id == null) {
            throw new IllegalArgumentException("Financial context id is required");
        }
        if (name == null) {
            throw new IllegalArgumentException("Financial context name is required");
        }
        if (type == null) {
            throw new IllegalArgumentException("Financial context type is required");
        }
        if (!type.isActive()) {
            throw new IllegalArgumentException("Financial context type must be active");
        }
        if (clock == null) {
            throw new IllegalArgumentException("Clock is required");
        }

        var now = Instant.now(clock);
        return new FinancialContext(
            id,
            name,
            type,
            document == null ? FiscalDocument.empty() : document,
            FinancialContextStatus.ACTIVE,
            now,
            now,
            null
        );
    }

    public void deactivate(Clock clock) {
        if (clock == null) {
            throw new IllegalArgumentException("Clock is required");
        }
        if (!isActive()) {
            return;
        }

        var now = Instant.now(clock);
        status = FinancialContextStatus.INACTIVE;
        updatedAt = now;
        deactivatedAt = now;
    }

    public boolean isActive() {
        return status == FinancialContextStatus.ACTIVE;
    }

    public UUID id() {
        return id;
    }

    public FinancialContextName name() {
        return name;
    }

    public FinancialContextType type() {
        return type;
    }

    public FiscalDocument document() {
        return document;
    }

    public FinancialContextStatus status() {
        return status;
    }

    public Instant createdAt() {
        return createdAt;
    }

    public Instant updatedAt() {
        return updatedAt;
    }

    public Instant deactivatedAt() {
        return deactivatedAt;
    }
}
