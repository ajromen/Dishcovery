package rs.ac.uns.ftn.dishcovery.dto.pantry;

import java.time.LocalDate;
import jakarta.validation.constraints.*;

public record PantryEntryRequest(
        @NotNull @Positive Long ingredientId,
        @NotNull @PositiveOrZero Double quantity,
        @Positive Long unitId,
        LocalDate expiryDate
) {}
