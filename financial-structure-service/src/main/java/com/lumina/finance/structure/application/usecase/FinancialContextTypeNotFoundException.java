package com.lumina.finance.structure.application.usecase;

import java.util.UUID;

public final class FinancialContextTypeNotFoundException extends RuntimeException {

    public FinancialContextTypeNotFoundException(UUID typeId) {
        super("Financial context type not found: " + typeId);
    }
}
