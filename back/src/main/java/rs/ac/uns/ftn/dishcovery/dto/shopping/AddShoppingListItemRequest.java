package rs.ac.uns.ftn.dishcovery.dto.shopping;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record AddShoppingListItemRequest(
        @NotNull @Positive Long ingredientId,
        @NotNull @Positive Double quantity,
        @NotNull @Positive Long unitId
) {}
