package com.lumina.finance.structure.application.usecase;

import com.lumina.finance.structure.application.port.in.CreateFinancialContextCommand;
import com.lumina.finance.structure.application.port.in.CreateFinancialContextResult;
import com.lumina.finance.structure.application.port.out.FinancialContextRepository;
import com.lumina.finance.structure.application.port.out.FinancialContextTypeRepository;
import com.lumina.finance.structure.application.port.out.IdGenerator;
import com.lumina.finance.structure.domain.model.FinancialContext;
import com.lumina.finance.structure.domain.valueobject.FinancialContextName;
import com.lumina.finance.structure.domain.valueobject.FiscalDocument;
import java.time.Clock;

public final class CreateFinancialContextUseCase {

    private final FinancialContextRepository financialContextRepository;
    private final FinancialContextTypeRepository financialContextTypeRepository;
    private final IdGenerator idGenerator;
    private final Clock clock;

    public CreateFinancialContextUseCase(
        FinancialContextRepository financialContextRepository,
        FinancialContextTypeRepository financialContextTypeRepository,
        IdGenerator idGenerator,
        Clock clock
    ) {
        if (financialContextRepository == null) {
            throw new IllegalArgumentException("Financial context repository is required");
        }
        if (financialContextTypeRepository == null) {
            throw new IllegalArgumentException("Financial context type repository is required");
        }
        if (idGenerator == null) {
            throw new IllegalArgumentException("Id generator is required");
        }
        if (clock == null) {
            throw new IllegalArgumentException("Clock is required");
        }

        this.financialContextRepository = financialContextRepository;
        this.financialContextTypeRepository = financialContextTypeRepository;
        this.idGenerator = idGenerator;
        this.clock = clock;
    }

    public CreateFinancialContextResult execute(CreateFinancialContextCommand command) {
        if (command == null) {
            throw new IllegalArgumentException("Create financial context command is required");
        }
        if (command.typeId() == null) {
            throw new IllegalArgumentException("Financial context type id is required");
        }

        var name = FinancialContextName.of(command.name());
        var type = financialContextTypeRepository.findById(command.typeId())
            .orElseThrow(() -> new FinancialContextTypeNotFoundException(command.typeId()));

        if (!type.isActive()) {
            throw new InactiveFinancialContextTypeException(command.typeId());
        }

        if (financialContextRepository.existsActiveByNormalizedName(name.normalizedKey())) {
            throw new DuplicateFinancialContextNameException(name.value());
        }

        var financialContext = FinancialContext.create(
            idGenerator.generate(),
            name,
            type,
            FiscalDocument.of(command.fiscalDocument()),
            clock
        );

        var saved = financialContextRepository.save(financialContext);

        return new CreateFinancialContextResult(
            saved.id(),
            saved.name().value(),
            saved.type().id(),
            saved.type().name().value(),
            saved.document().value().orElse(null),
            saved.status(),
            saved.createdAt()
        );
    }
}
