package rs.ac.uns.ftn.dishcovery.dto.recipe;

import java.util.List;

public record PantryMatchResponse(int owned, int total, List<String> missing) {}