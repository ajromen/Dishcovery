package rs.ac.uns.ftn.dishcovery.dto.recipe;
import jakarta.validation.constraints.*;
public record RatingRequest(@NotNull @Min(1) @Max(5) Integer value) {}
