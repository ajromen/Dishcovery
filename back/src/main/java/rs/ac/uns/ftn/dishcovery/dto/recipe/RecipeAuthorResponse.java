package rs.ac.uns.ftn.dishcovery.dto.recipe;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.UUID;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record RecipeAuthorResponse(UUID id, String username, String profilePicture) {}