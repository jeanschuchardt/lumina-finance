package com.lumina.finance.structure.application.port.in;

import com.lumina.finance.structure.domain.model.FinancialContextTypeStatus;
import java.time.Instant;
import java.util.UUID;

public record CreateFinancialContextTypeResult(
    UUID id,
    String name,
    FinancialContextTypeStatus status,
    Instant createdAt
) {
}
