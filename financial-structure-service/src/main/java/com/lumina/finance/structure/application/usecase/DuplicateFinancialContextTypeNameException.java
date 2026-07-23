package com.lumina.finance.structure.application.usecase;

public final class DuplicateFinancialContextTypeNameException extends RuntimeException {

    public DuplicateFinancialContextTypeNameException(String name) {
        super("Active financial context type already exists with name: " + name);
    }
}
