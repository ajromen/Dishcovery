package rs.ac.uns.ftn.dishcovery.dto.pantry;
import java.time.LocalDate;
public record PantryEntryResponse(Long id, Long ingredientId, String ingredientName,
        Double quantity, Long unitId, String unitName, LocalDate expiryDate,
        String brand, String unitAbbreviation) {}
