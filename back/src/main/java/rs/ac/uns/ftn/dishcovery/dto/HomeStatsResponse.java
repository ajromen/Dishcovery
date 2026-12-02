package rs.ac.uns.ftn.dishcovery.dto;

public record HomeStatsResponse(
    long pantryItemCount,
    long savedRecipeCount,
    long readyToCookCount
){}