package rs.ac.uns.ftn.dishcovery.dto.pantry;
import java.time.LocalDate;
import jakarta.validation.constraints.*;

public record PantryEntryRequest(
        @NotNull @Positive Long ingredientId,
        @PositiveOrZero Double quantity,
        @Positive Long unitId,
        LocalDate expiryDate,
        @Size(max = 200) String brand
) {}
