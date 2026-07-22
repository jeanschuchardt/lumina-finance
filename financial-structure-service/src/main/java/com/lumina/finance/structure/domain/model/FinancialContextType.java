package com.lumina.finance.structure.domain.model;

import com.lumina.finance.structure.domain.valueobject.FinancialContextTypeName;
import java.time.Clock;
import java.time.Instant;
import java.util.UUID;

public final class FinancialContextType {

    private final UUID id;
    private final FinancialContextTypeName name;
    private FinancialContextTypeStatus status;
    private final Instant createdAt;
    private Instant updatedAt;
    private Instant deactivatedAt;

    private FinancialContextType(
        UUID id,
        FinancialContextTypeName name,
        FinancialContextTypeStatus status,
        Instant createdAt,
        Instant updatedAt,
        Instant deactivatedAt
    ) {
        this.id = id;
        this.name = name;
        this.status = status;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.deactivatedAt = deactivatedAt;
    }

    public static FinancialContextType create(
        UUID id,
        FinancialContextTypeName name,
        Clock clock
    ) {
        if (id == null) {
            throw new IllegalArgumentException("Financial context type id is required");
        }
        if (name == null) {
            throw new IllegalArgumentException("Financial context type name is required");
        }
        if (clock == null) {
            throw new IllegalArgumentException("Clock is required");
        }

        var now = Instant.now(clock);
        return new FinancialContextType(
            id,
            name,
            FinancialContextTypeStatus.ACTIVE,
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
        status = FinancialContextTypeStatus.INACTIVE;
        updatedAt = now;
        deactivatedAt = now;
    }

    public boolean isActive() {
        return status == FinancialContextTypeStatus.ACTIVE;
    }

    public UUID id() {
        return id;
    }

    public FinancialContextTypeName name() {
        return name;
    }

    public FinancialContextTypeStatus status() {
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
