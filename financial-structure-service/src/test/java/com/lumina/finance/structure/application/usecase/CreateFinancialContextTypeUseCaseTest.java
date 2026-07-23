package com.lumina.finance.structure.application.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.lumina.finance.structure.application.port.in.CreateFinancialContextTypeCommand;
import com.lumina.finance.structure.application.port.out.FinancialContextTypeRepository;
import com.lumina.finance.structure.application.port.out.IdGenerator;
import com.lumina.finance.structure.domain.model.FinancialContextType;
import com.lumina.finance.structure.domain.model.FinancialContextTypeStatus;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class CreateFinancialContextTypeUseCaseTest {

    private static final Clock FIXED_CLOCK = Clock.fixed(
        Instant.parse("2026-07-22T12:00:00Z"),
        ZoneOffset.UTC
    );
    private static final UUID GENERATED_ID = UUID.fromString(
        "11111111-1111-1111-1111-111111111111"
    );

    private final FakeFinancialContextTypeRepository repository =
        new FakeFinancialContextTypeRepository();
    private final IdGenerator idGenerator = () -> GENERATED_ID;
    private final CreateFinancialContextTypeUseCase useCase =
        new CreateFinancialContextTypeUseCase(repository, idGenerator, FIXED_CLOCK);

    @Test
    void shouldCreateFinancialContextType() {
        var result = useCase.execute(new CreateFinancialContextTypeCommand("  Casa   Familiar "));

        assertThat(result.id()).isEqualTo(GENERATED_ID);
        assertThat(result.name()).isEqualTo("Casa Familiar");
        assertThat(result.status()).isEqualTo(FinancialContextTypeStatus.ACTIVE);
        assertThat(result.createdAt()).isEqualTo(Instant.parse("2026-07-22T12:00:00Z"));

        assertThat(repository.savedByNormalizedName).containsKey("casa familiar");
    }

    @Test
    void shouldRejectDuplicateActiveNameUsingNormalizedKey() {
        useCase.execute(new CreateFinancialContextTypeCommand("Casa Familiar"));

        assertThatThrownBy(() ->
            useCase.execute(new CreateFinancialContextTypeCommand(" casa   familiar "))
        )
            .isInstanceOf(DuplicateFinancialContextTypeNameException.class)
            .hasMessage("Active financial context type already exists with name: casa familiar");
    }

    @Test
    void shouldRejectNullCommand() {
        assertThatThrownBy(() -> useCase.execute(null))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessage("Create financial context type command is required");
    }

    @Test
    void shouldRejectNullRepository() {
        assertThatThrownBy(() ->
            new CreateFinancialContextTypeUseCase(null, idGenerator, FIXED_CLOCK)
        )
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessage("Financial context type repository is required");
    }

    @Test
    void shouldRejectNullIdGenerator() {
        assertThatThrownBy(() ->
            new CreateFinancialContextTypeUseCase(repository, null, FIXED_CLOCK)
        )
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessage("Id generator is required");
    }

    @Test
    void shouldRejectNullClock() {
        assertThatThrownBy(() ->
            new CreateFinancialContextTypeUseCase(repository, idGenerator, null)
        )
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessage("Clock is required");
    }

    private static final class FakeFinancialContextTypeRepository
        implements FinancialContextTypeRepository {

        private final Map<String, FinancialContextType> savedByNormalizedName = new HashMap<>();
        private final Map<UUID, FinancialContextType> savedById = new HashMap<>();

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
