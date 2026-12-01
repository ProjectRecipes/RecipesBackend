package rs.recipes.projectrecipesbackend.service;

import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import rs.recipes.projectrecipesbackend.domain.lookup.*;
import rs.recipes.projectrecipesbackend.dto.LookupDto;
import rs.recipes.projectrecipesbackend.dto.LookupRequest;
import rs.recipes.projectrecipesbackend.repository.*;

import java.util.List;
import java.util.function.Supplier;

/** CRUD for recipe types, ingredient categories and allergens (US-3.2). */
@Service
@RequiredArgsConstructor
public class LookupService {

    private final MealTypeRepository mealTypeRepository;
    private final DishTypeRepository dishTypeRepository;
    private final DietTypeRepository dietTypeRepository;
    private final IngredientCategoryRepository ingredientCategoryRepository;
    private final AllergenRepository allergenRepository;

    /** Repository and constructor for one lookup table. */
    private record Catalog(JpaRepository<LookupEntity, Long> repository, Supplier<LookupEntity> factory) {}

    @Transactional(readOnly = true)
    public List<LookupDto> getAll(LookupType type) {
        return catalog(type).repository().findAll(Sort.by("name")).stream()
                .map(this::toDto)
                .toList();
    }

    @Transactional
    public LookupDto create(LookupType type, LookupRequest request) {
        Catalog catalog = catalog(type);
        String name = request.name().trim();
        checkNameIsFree(catalog, name, null);

        LookupEntity entity = catalog.factory().get();
        entity.setName(name);
        return toDto(catalog.repository().save(entity));
    }

    @Transactional
    public LookupDto update(LookupType type, Long id, LookupRequest request) {
        Catalog catalog = catalog(type);
        LookupEntity entity = findOrThrow(catalog, id);
        String name = request.name().trim();
        checkNameIsFree(catalog, name, id);

        entity.setName(name);
        return toDto(catalog.repository().save(entity));
    }

    @Transactional
    public void delete(LookupType type, Long id) {
        Catalog catalog = catalog(type);
        LookupEntity entity = findOrThrow(catalog, id);
        try {
            catalog.repository().delete(entity);
            catalog.repository().flush();
        } catch (DataIntegrityViolationException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "\"" + entity.getName() + "\" is used by recipes or ingredients and cannot be deleted.");
        }
    }

    private void checkNameIsFree(Catalog catalog, String name, Long currentId) {
        boolean taken = catalog.repository().findAll().stream()
                .anyMatch(e -> e.getName().equalsIgnoreCase(name) && !e.getId().equals(currentId));
        if (taken) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "\"" + name + "\" already exists.");
        }
    }

    private LookupEntity findOrThrow(Catalog catalog, Long id) {
        return catalog.repository().findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Item not found."));
    }

    private LookupDto toDto(LookupEntity entity) {
        return new LookupDto(entity.getId(), entity.getName());
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private Catalog catalog(LookupType type) {
        return switch (type) {
            case MEAL_TYPES -> new Catalog((JpaRepository) mealTypeRepository, MealType::new);
            case DISH_TYPES -> new Catalog((JpaRepository) dishTypeRepository, DishType::new);
            case DIET_TYPES -> new Catalog((JpaRepository) dietTypeRepository, DietType::new);
            case INGREDIENT_CATEGORIES -> new Catalog((JpaRepository) ingredientCategoryRepository, IngredientCategory::new);
            case ALLERGENS -> new Catalog((JpaRepository) allergenRepository, Allergen::new);
        };
    }
}
