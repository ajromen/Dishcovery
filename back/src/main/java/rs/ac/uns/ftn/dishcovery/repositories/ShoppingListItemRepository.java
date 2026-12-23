package rs.ac.uns.ftn.dishcovery.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import rs.ac.uns.ftn.dishcovery.models.ShoppingListItem;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ShoppingListItemRepository extends JpaRepository<ShoppingListItem, Long> {

    List<ShoppingListItem> findByShoppingList_IdAndShoppingList_User_IdOrderByIdAsc(
            Long shoppingListId, UUID userId);

    Optional<ShoppingListItem> findByIdAndShoppingList_IdAndShoppingList_User_Id(
            Long id, Long shoppingListId, UUID userId);
}
