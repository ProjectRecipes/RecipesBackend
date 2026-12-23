package rs.recipes.projectrecipesbackend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import rs.recipes.projectrecipesbackend.domain.PantryItem;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface PantryItemRepository extends JpaRepository<PantryItem, Long> {
    List<PantryItem> findByUserId(Long userId);

    List<PantryItem> findByUserIdOrderByIngredientNameAsc(Long userId);

    /** Finds the item only if it belongs to the given user. */
    Optional<PantryItem> findByIdAndUserId(Long id, Long userId);

    /** Items that expire in the given period (both dates included) and whose owner was not reminded yet. */
    List<PantryItem> findByExpiryNotifiedFalseAndExpiryDateBetween(LocalDate from, LocalDate to);
}