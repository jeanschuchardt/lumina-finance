package com.lumina.finance.structure.application.port.out;

import com.lumina.finance.structure.domain.model.FinancialContext;

public interface FinancialContextRepository {

    boolean existsActiveByNormalizedName(String normalizedName);

    FinancialContext save(FinancialContext financialContext);
}
