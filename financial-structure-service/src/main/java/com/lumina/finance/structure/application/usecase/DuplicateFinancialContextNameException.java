package com.lumina.finance.structure.application.usecase;

public final class DuplicateFinancialContextNameException extends RuntimeException {

    public DuplicateFinancialContextNameException(String name) {
        super("Active financial context already exists with name: " + name);
    }
}
