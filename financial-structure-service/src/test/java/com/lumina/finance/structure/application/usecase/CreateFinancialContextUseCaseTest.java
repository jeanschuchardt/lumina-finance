package com.lumina.finance.structure.application.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.lumina.finance.structure.application.port.in.CreateFinancialContextCommand;
import com.lumina.finance.structure.application.port.out.FinancialContextRepository;
import com.lumina.finance.structure.application.port.out.FinancialContextTypeRepository;
import com.lumina.finance.structure.application.port.out.IdGenerator;
import com.lumina.finance.structure.domain.model.FinancialContext;
import com.lumina.finance.structure.domain.model.FinancialContextStatus;
import com.lumina.finance.structure.domain.model.FinancialContextType;
import com.lumina.finance.structure.domain.valueobject.FinancialContextTypeName;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class CreateFinancialContextUseCaseTest {

    private static final Clock FIXED_CLOCK = Clock.fixed(
        Instant.parse("2026-07-22T12:00:00Z"),
        ZoneOffset.UTC
    );
    private static final UUID GENERATED_CONTEXT_ID = UUID.fromString(
        "22222222-2222-2222-2222-222222222222"
    );
    private static final UUID TYPE_ID = UUID.fromString(
        "11111111-1111-1111-1111-111111111111"
    );

    private final FakeFinancialContextRepository financialContextRepository =
        new FakeFinancialContextRepository();
    private final FakeFinancialContextTypeRepository financialContextTypeRepository =
        new FakeFinancialContextTypeRepository();
    private final IdGenerator idGenerator = () -> GENERATED_CONTEXT_ID;
    private final CreateFinancialContextUseCase useCase = new CreateFinancialContextUseCase(
        financialContextRepository,
        financialContextTypeRepository,
        idGenerator,
        FIXED_CLOCK
    );

    @Test
    void shouldCreateFinancialContext() {
        financialContextTypeRepository.save(activeType(TYPE_ID, "Pessoal"));

        var result = useCase.execute(
            new CreateFinancialContextCommand("  Casa   Principal ", TYPE_ID, " 123.456.789-00 ")
        );

        assertThat(result.id()).isEqualTo(GENERATED_CONTEXT_ID);
        assertThat(result.name()).isEqualTo("Casa Principal");
        assertThat(result.typeId()).isEqualTo(TYPE_ID);
        assertThat(result.typeName()).isEqualTo("Pessoal");
        assertThat(result.fiscalDocument()).isEqualTo("123.456.789-00");
        assertThat(result.status()).isEqualTo(FinancialContextStatus.ACTIVE);
        assertThat(result.createdAt()).isEqualTo(Instant.parse("2026-07-22T12:00:00Z"));

        assertThat(financialContextRepository.savedByNormalizedName)
            .containsKey("casa principal");
    }

    @Test
    void shouldCreateFinancialContextWithoutFiscalDocument() {
        financialContextTypeRepository.save(activeType(TYPE_ID, "Projeto"));

        var result = useCase.execute(
            new CreateFinancialContextCommand("Rezo", TYPE_ID, null)
        );

        assertThat(result.name()).isEqualTo("Rezo");
        assertThat(result.fiscalDocument()).isNull();
    }

    @Test
    void shouldRejectUnknownFinancialContextType() {
        assertThatThrownBy(() ->
            useCase.execute(new CreateFinancialContextCommand("Casa", TYPE_ID, null))
        )
            .isInstanceOf(FinancialContextTypeNotFoundException.class)
            .hasMessage("Financial context type not found: " + TYPE_ID);
    }

    @Test
    void shouldRejectInactiveFinancialContextType() {
        var type = activeType(TYPE_ID, "Pessoal");
        type.deactivate(FIXED_CLOCK);
        financialContextTypeRepository.save(type);

        assertThatThrownBy(() ->
            useCase.execute(new CreateFinancialContextCommand("Casa", TYPE_ID, null))
        )
            .isInstanceOf(InactiveFinancialContextTypeException.class)
            .hasMessage("Financial context type must be active: " + TYPE_ID);
    }

    @Test
    void shouldRejectDuplicateActiveFinancialContextNameUsingNormalizedKey() {
        financialContextTypeRepository.save(activeType(TYPE_ID, "Pessoal"));
        useCase.execute(new CreateFinancialContextCommand("Casa Principal", TYPE_ID, null));

        assertThatThrownBy(() ->
            useCase.execute(new CreateFinancialContextCommand(" casa   principal ", TYPE_ID, null))
        )
            .isInstanceOf(DuplicateFinancialContextNameException.class)
            .hasMessage("Active financial context already exists with name: casa principal");
    }

    @Test
    void shouldRejectNullCommand() {
        assertThatThrownBy(() -> useCase.execute(null))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessage("Create financial context command is required");
    }

    @Test
    void shouldRejectNullTypeId() {
        assertThatThrownBy(() ->
            useCase.execute(new CreateFinancialContextCommand("Casa", null, null))
        )
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessage("Financial context type id is required");
    }

    @Test
    void shouldRejectNullFinancialContextRepository() {
        assertThatThrownBy(() -> new CreateFinancialContextUseCase(
            null,
            financialContextTypeRepository,
            idGenerator,
            FIXED_CLOCK
        ))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessage("Financial context repository is required");
    }

    @Test
    void shouldRejectNullFinancialContextTypeRepository() {
        assertThatThrownBy(() -> new CreateFinancialContextUseCase(
            financialContextRepository,
            null,
            idGenerator,
            FIXED_CLOCK
        ))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessage("Financial context type repository is required");
    }

    @Test
    void shouldRejectNullIdGenerator() {
        assertThatThrownBy(() -> new CreateFinancialContextUseCase(
            financialContextRepository,
            financialContextTypeRepository,
            null,
            FIXED_CLOCK
        ))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessage("Id generator is required");
    }

    @Test
    void shouldRejectNullClock() {
        assertThatThrownBy(() -> new CreateFinancialContextUseCase(
            financialContextRepository,
            financialContextTypeRepository,
            idGenerator,
            null
        ))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessage("Clock is required");
    }

    private static FinancialContextType activeType(UUID id, String name) {
        return FinancialContextType.create(
            id,
            FinancialContextTypeName.of(name),
            FIXED_CLOCK
        );
    }

    private static final class FakeFinancialContextRepository
        implements FinancialContextRepository {

        private final Map<String, FinancialContext> savedByNormalizedName = new HashMap<>();

        @Override
        public boolean existsActiveByNormalizedName(String normalizedName) {
            return savedByNormalizedName.containsKey(normalizedName);
        }

        @Override
        public FinancialContext save(FinancialContext financialContext) {
            savedByNormalizedName.put(financialContext.name().normalizedKey(), financialContext);
            return financialContext;
        }
    }

    private static final class FakeFinancialContextTypeRepository
        implements FinancialContextTypeRepository {

        private final Map<UUID, FinancialContextType> savedById = new HashMap<>();
        private final Map<String, FinancialContextType> savedByNormalizedName = new HashMap<>();

        @Override
        public Optional<FinancialContextType> findById(UUID id) {
            return Optional.ofNullable(savedById.get(id));
        }

        @Override
        public boolean existsActiveByNormalizedName(String normalizedName) {
            return savedByNormalizedName.containsKey(normalizedName);
        }

        @Override
        public FinancialContextType save(FinancialContextType financialContextType) {
            savedById.put(financialContextType.id(), financialContextType);
            savedByNormalizedName.put(
                financialContextType.name().normalizedKey(),
                financialContextType
            );
            return financialContextType;
        }
    }
}
