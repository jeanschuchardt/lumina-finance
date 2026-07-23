package com.lumina.finance.structure.application.usecase;

import com.lumina.finance.structure.application.port.in.CreateFinancialContextTypeCommand;
import com.lumina.finance.structure.application.port.in.CreateFinancialContextTypeResult;
import com.lumina.finance.structure.application.port.out.FinancialContextTypeRepository;
import com.lumina.finance.structure.application.port.out.IdGenerator;
import com.lumina.finance.structure.domain.model.FinancialContextType;
import com.lumina.finance.structure.domain.valueobject.FinancialContextTypeName;
import java.time.Clock;

public final class CreateFinancialContextTypeUseCase {

    private final FinancialContextTypeRepository repository;
    private final IdGenerator idGenerator;
    private final Clock clock;

    public CreateFinancialContextTypeUseCase(
        FinancialContextTypeRepository repository,
        IdGenerator idGenerator,
        Clock clock
    ) {
        if (repository == null) {
            throw new IllegalArgumentException("Financial context type repository is required");
        }
        if (idGenerator == null) {
            throw new IllegalArgumentException("Id generator is required");
        }
        if (clock == null) {
            throw new IllegalArgumentException("Clock is required");
        }

        this.repository = repository;
        this.idGenerator = idGenerator;
        this.clock = clock;
    }

    public CreateFinancialContextTypeResult execute(CreateFinancialContextTypeCommand command) {
        if (command == null) {
            throw new IllegalArgumentException("Create financial context type command is required");
        }

        var name = FinancialContextTypeName.of(command.name());

        if (repository.existsActiveByNormalizedName(name.normalizedKey())) {
            throw new DuplicateFinancialContextTypeNameException(name.value());
        }

        var financialContextType = FinancialContextType.create(
            idGenerator.generate(),
            name,
            clock
        );

        var saved = repository.save(financialContextType);

        return new CreateFinancialContextTypeResult(
            saved.id(),
            saved.name().value(),
            saved.status(),
            saved.createdAt()
        );
    }
}
