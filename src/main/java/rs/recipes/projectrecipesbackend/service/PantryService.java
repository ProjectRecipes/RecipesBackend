package rs.recipes.projectrecipesbackend.service;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import rs.recipes.projectrecipesbackend.domain.Ingredient;
import rs.recipes.projectrecipesbackend.domain.PantryItem;
import rs.recipes.projectrecipesbackend.domain.User;
import rs.recipes.projectrecipesbackend.dto.IngredientDto;
import rs.recipes.projectrecipesbackend.dto.PantryItemDto;
import rs.recipes.projectrecipesbackend.dto.PantryItemRequest;
import rs.recipes.projectrecipesbackend.repository.IngredientRepository;
import rs.recipes.projectrecipesbackend.repository.PantryItemRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

/** The user's ingredient list (functionality 10). A user only sees and changes their own items. */
@Service
@RequiredArgsConstructor
public class PantryService {

    private final PantryItemRepository pantryItemRepository;
    private final IngredientRepository ingredientRepository;

    /** Predefined ingredients, optionally filtered by name (for choosing an ingredient). */
    @Transactional(readOnly = true)
    public List<IngredientDto> getIngredients(String name) {
        List<Ingredient> ingredients = name == null || name.isBlank()
                ? ingredientRepository.findAllByOrderByNameAsc()
                : ingredientRepository.findByNameContainingIgnoreCaseOrderByNameAsc(name.trim());
        return ingredients.stream().map(this::toIngredientDto).toList();
    }

    @Transactional(readOnly = true)
    public List<PantryItemDto> getMine(Long userId) {
        return pantryItemRepository.findByUserIdOrderByIngredientNameAsc(userId).stream()
                .map(this::toDto)
                .toList();
    }

    @Transactional
    public PantryItemDto add(User user, PantryItemRequest request) {
        PantryItem item = new PantryItem();
        item.setUser(user);
        applyRequest(item, request);
        return toDto(pantryItemRepository.save(item));
    }

    @Transactional
    public PantryItemDto update(Long userId, Long id, PantryItemRequest request) {
        PantryItem item = findOwnOrThrow(userId, id);
        Long oldIngredientId = item.getIngredient().getId();
        LocalDate oldExpiryDate = item.getExpiryDate();
        applyRequest(item, request);
        // The expiry reminder is sent again only for a new ingredient or expiry date, not for e.g. a new quantity.
        if (!oldIngredientId.equals(request.ingredientId()) || !Objects.equals(oldExpiryDate, request.expiryDate())) {
            item.setExpiryNotified(false);
        }
        return toDto(pantryItemRepository.save(item));
    }

    @Transactional
    public void delete(Long userId, Long id) {
        pantryItemRepository.delete(findOwnOrThrow(userId, id));
    }

    private void applyRequest(PantryItem item, PantryItemRequest request) {
        Ingredient ingredient = ingredientRepository.findById(request.ingredientId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Ingredient not found."));
        item.setIngredient(ingredient);
        item.setBrand(blankToNull(request.brand()));
        item.setQuantity(request.quantity());
        // Without a unit, the ingredient's default unit is used.
        item.setUnit(request.unit() != null ? request.unit() : ingredient.getUnit());
        item.setExpiryDate(request.expiryDate());
    }

    /** Another user's item is treated as not found, so its existence is not revealed. */
    private PantryItem findOwnOrThrow(Long userId, Long id) {
        return pantryItemRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Item not found."));
    }

    private PantryItemDto toDto(PantryItem item) {
        return new PantryItemDto(
                item.getId(),
                toIngredientDto(item.getIngredient()),
                item.getBrand(),
                item.getQuantity(),
                item.getUnit(),
                item.getExpiryDate());
    }

    private IngredientDto toIngredientDto(Ingredient ingredient) {
        return new IngredientDto(
                ingredient.getId(),
                ingredient.getName(),
                ingredient.getCategory().getName(),
                ingredient.getUnit(),
                ingredient.getBrand());
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}