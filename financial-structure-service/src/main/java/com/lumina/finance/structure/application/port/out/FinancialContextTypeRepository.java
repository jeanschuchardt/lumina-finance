package com.lumina.finance.structure.application.port.out;

import com.lumina.finance.structure.domain.model.FinancialContextType;
import java.util.Optional;
import java.util.UUID;

public interface FinancialContextTypeRepository {

    Optional<FinancialContextType> findById(UUID id);

    boolean existsActiveByNormalizedName(String normalizedName);

    FinancialContextType save(FinancialContextType financialContextType);
}
