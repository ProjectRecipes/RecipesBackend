package rs.recipes.projectrecipesbackend.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import rs.recipes.projectrecipesbackend.domain.*;
import rs.recipes.projectrecipesbackend.domain.lookup.DietType;
import rs.recipes.projectrecipesbackend.domain.lookup.LookupEntity;
import rs.recipes.projectrecipesbackend.dto.*;
import rs.recipes.projectrecipesbackend.repository.*;

import java.util.Comparator;
import java.util.HashSet;
import java.util.List;

@Service
public class RecipeService {

    @Autowired
    private RecipeRepository recipeRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private MealTypeRepository mealTypeRepository;

    @Autowired
    private DishTypeRepository dishTypeRepository;

    @Autowired
    private DietTypeRepository dietTypeRepository;

    @Autowired
    private IngredientRepository ingredientRepository;

    @Transactional
    public RecipeDetailsResponse createRecipe(Long authorId, CreateRecipeRequest request) {
        User author = userRepository.findById(authorId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found."));

        Recipe recipe = new Recipe();
        recipe.setTitle(request.getTitle().trim());
        recipe.setAuthor(author);
        recipe.setAuthorRegion(author.getRegion());
        recipe.setMealType(mealTypeRepository.findById(request.getMealTypeId())
                .orElseThrow(() -> badRequest("Meal type does not exist.")));
        recipe.setDishType(dishTypeRepository.findById(request.getDishTypeId())
                .orElseThrow(() -> badRequest("Dish type does not exist.")));
        recipe.setDietTypes(loadDietTypes(request.getDietTypeIds()));
        recipe.setServings(request.getServings());
        recipe.setPrepTimeMinutes(request.getPrepTimeMinutes());
        recipe.setStory(blankToNull(request.getStory()));

        if (request.getIngredients() != null) {
            for (RecipeIngredientRequest item : request.getIngredients()) {
                Ingredient ingredient = ingredientRepository.findById(item.getIngredientId())
                        .orElseThrow(() -> badRequest("Ingredient with id " + item.getIngredientId() + " does not exist."));

                RecipeIngredient recipeIngredient = new RecipeIngredient();
                recipeIngredient.setIngredient(ingredient);
                recipeIngredient.setQuantity(item.getQuantity());
                if (item.getUnit() != null) {
                    recipeIngredient.setUnit(item.getUnit());
                } else if (item.getQuantity() != null) {
                    recipeIngredient.setUnit(ingredient.getUnit());
                }
                recipe.addIngredient(recipeIngredient);
            }
        }

        if (request.getSteps() != null) {
            int order = 1;
            for (RecipeStepRequest item : request.getSteps()) {
                RecipeStep step = new RecipeStep();
                step.setStepOrder(order++);
                step.setTitle(blankToNull(item.getTitle()));
                step.setDescription(item.getDescription().trim());
                step.setPreparationType(item.getPreparationType());
                step.setDurationMinutes(item.getDurationMinutes());
                recipe.addStep(step);
            }
        }

        recipeRepository.save(recipe);
        return toDetails(recipe);
    }

    @Transactional(readOnly = true)
    public RecipeDetailsResponse getRecipe(Long id) {
        Recipe recipe = recipeRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Recipe not found."));
        return toDetails(recipe);
    }

    private HashSet<DietType> loadDietTypes(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return new HashSet<>();
        }
        HashSet<Long> uniqueIds = new HashSet<>(ids);
        List<DietType> found = dietTypeRepository.findAllById(uniqueIds);
        if (found.size() != uniqueIds.size()) {
            throw badRequest("One or more diet types do not exist.");
        }
        return new HashSet<>(found);
    }

    private RecipeDetailsResponse toDetails(Recipe recipe) {
        return new RecipeDetailsResponse(
                recipe.getId(),
                recipe.getTitle(),
                new AuthorDto(recipe.getAuthor().getId(), recipe.getAuthor().getUsername()),
                toLookup(recipe.getMealType()),
                toLookup(recipe.getDishType()),
                recipe.getDietTypes().stream()
                        .map(this::toLookup)
                        .sorted(Comparator.comparing(LookupDto::id))
                        .toList(),
                allergens(recipe),
                recipe.getServings(),
                recipe.getPrepTimeMinutes(),
                recipe.getStory(),
                recipe.getAuthorRegion(),
                recipe.getIngredients().stream().map(this::toIngredientResponse).toList(),
                recipe.getSteps().stream()
                        .sorted(Comparator.comparing(RecipeStep::getStepOrder))
                        .map(this::toStepResponse)
                        .toList(),
                recipe.getCreatedAt(),
                recipe.getUpdatedAt());
    }

    private List<LookupDto> allergens(Recipe recipe) {
        return recipe.getIngredients().stream()
                .flatMap(recipeIngredient -> recipeIngredient.getIngredient().getAllergens().stream())
                .map(this::toLookup)
                .distinct()
                .sorted(Comparator.comparing(LookupDto::id))
                .toList();
    }

    private RecipeIngredientResponse toIngredientResponse(RecipeIngredient recipeIngredient) {
        Ingredient ingredient = recipeIngredient.getIngredient();
        return new RecipeIngredientResponse(
                ingredient.getId(),
                ingredient.getName(),
                recipeIngredient.getQuantity(),
                recipeIngredient.getUnit() != null ? recipeIngredient.getUnit().name() : null,
                ingredient.getType().name(),
                ingredient.getBrand(),
                ingredient.getTextColor());
    }

    private LookupDto toLookup(LookupEntity entity) {
        return new LookupDto(entity.getId(), entity.getName());
    }

    private static ResponseStatusException badRequest(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    private RecipeStepResponse toStepResponse(RecipeStep step) {
        return new RecipeStepResponse(
                step.getStepOrder(),
                step.getTitle(),
                step.getDescription(),
                step.getPreparationType().name(),
                step.getDurationMinutes());
    }

}