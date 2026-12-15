package rs.ac.uns.ftn.dishcovery.dto.recipe;
import jakarta.validation.constraints.*;
import java.util.List;
import java.util.UUID;

public record CommentRequest(
        @NotBlank @Size(max = 2200) String text,
        @Positive Long parentId,
        @Size(max = 6) List<@NotNull UUID> retainedImageIds
) {}
