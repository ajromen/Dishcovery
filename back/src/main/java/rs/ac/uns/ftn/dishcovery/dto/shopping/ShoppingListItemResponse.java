package rs.ac.uns.ftn.dishcovery.dto.shopping;

public record ShoppingListItemResponse(
        Long id,
        Long ingredientId,
        String ingredientName,
        Double quantity,
        Long unitId,
        String unitName,
        String unitAbbreviation,
        boolean bought
) {}
