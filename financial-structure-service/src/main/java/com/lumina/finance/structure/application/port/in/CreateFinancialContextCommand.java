package com.lumina.finance.structure.application.port.in;

import java.util.UUID;

public record CreateFinancialContextCommand(
    String name,
    UUID typeId,
    String fiscalDocument
) {
}
