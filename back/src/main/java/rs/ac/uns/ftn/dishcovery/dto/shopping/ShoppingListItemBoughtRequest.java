package rs.ac.uns.ftn.dishcovery.dto.shopping;

import jakarta.validation.constraints.NotNull;

public record ShoppingListItemBoughtRequest(@NotNull Boolean bought) {}
