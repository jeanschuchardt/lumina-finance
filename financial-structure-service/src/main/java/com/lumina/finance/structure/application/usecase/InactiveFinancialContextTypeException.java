package com.lumina.finance.structure.application.usecase;

import java.util.UUID;

public final class InactiveFinancialContextTypeException extends RuntimeException {

    public InactiveFinancialContextTypeException(UUID typeId) {
        super("Financial context type must be active: " + typeId);
    }
}
