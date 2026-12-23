package rs.ac.uns.ftn.dishcovery.dto.shopping;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public record ShoppingListResponse(
        Long id,
        String name,
        Instant creationTime,
        LocalDate shoppingDate,
        LocalTime shoppingTime,
        boolean permanentlyActive,
        boolean archived,
        List<ShoppingListItemResponse> items
) {}
