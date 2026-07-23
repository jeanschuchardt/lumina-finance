package com.lumina.finance.structure.application.port.in;

import com.lumina.finance.structure.domain.model.FinancialContextStatus;
import java.time.Instant;
import java.util.UUID;

public record CreateFinancialContextResult(
    UUID id,
    String name,
    UUID typeId,
    String typeName,
    String fiscalDocument,
    FinancialContextStatus status,
    Instant createdAt
) {
}
