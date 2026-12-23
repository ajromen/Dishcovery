package rs.ac.uns.ftn.dishcovery.dto.shopping;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.time.LocalTime;

public record ShoppingListRequest(
        @NotBlank @Size(max = 255) String name,
        LocalDate shoppingDate,
        LocalTime shoppingTime,
        Boolean permanentlyActive
) {
    @AssertTrue(message = "Shopping time requires a shopping date")
    public boolean isShoppingTimeValid() {
        return shoppingTime == null || shoppingDate != null;
    }
}
