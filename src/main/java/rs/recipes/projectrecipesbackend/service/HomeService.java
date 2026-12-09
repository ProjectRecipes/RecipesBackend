package rs.recipes.projectrecipesbackend.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import rs.recipes.projectrecipesbackend.domain.Rating;
import rs.recipes.projectrecipesbackend.domain.Recipe;
import rs.recipes.projectrecipesbackend.dto.RecipeSummaryDto;
import rs.recipes.projectrecipesbackend.repository.PantryItemRepository;
import rs.recipes.projectrecipesbackend.repository.RecipeRepository;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/** Home page (functionality 7): popular, newest and cookable recipes. */
@Service
@RequiredArgsConstructor
public class HomeService {

    private static final int POPULAR_PERIOD_DAYS = 30;
    private static final int MAX_MISSING_INGREDIENTS = 2;

    private final RecipeRepository recipeRepository;
    private final PantryItemRepository pantryItemRepository;
    private final RecipeSummaryMapper recipeSummaryMapper;

    /** Recipes rated in the last 30 days, best average first (ties: more ratings first). */
    @Transactional(readOnly = true)
    public List<RecipeSummaryDto> getPopularRecipes() {
        List<Recipe> recipes = recipeRepository.findAll();
        Map<Long, List<Rating>> ratings = recipeSummaryMapper.ratingsByRecipe(recipes);
        LocalDateTime since = LocalDateTime.now().minusDays(POPULAR_PERIOD_DAYS);

        List<PopularRecipe> popular = new ArrayList<>();
        for (Recipe recipe : recipes) {
            List<Rating> recent = ratings.getOrDefault(recipe.getId(), List.of()).stream()
                    .filter(rating -> !rating.getCreatedAt().isBefore(since))
                    .toList();
            if (!recent.isEmpty()) {
                popular.add(new PopularRecipe(recipe, RecipeSummaryMapper.average(recent), recent.size()));
            }
        }

        popular.sort(Comparator.comparingDouble(PopularRecipe::average).reversed()
                .thenComparing(Comparator.comparingInt(PopularRecipe::count).reversed()));

        return popular.stream()
                .map(p -> recipeSummaryMapper.toDto(p.recipe(), ratings, null))
                .toList();
    }

    /** All recipes, newest first. */
    @Transactional(readOnly = true)
    public List<RecipeSummaryDto> getNewestRecipes() {
        return recipeSummaryMapper.toDtos(recipeRepository.findAllByOrderByCreatedAtDesc());
    }

    /** Recipes the user can cook from their ingredients: at most 2 missing, fewest missing first. */
    @Transactional(readOnly = true)
    public List<RecipeSummaryDto> getCookableRecipes(Long userId) {
        Set<Long> userIngredientIds = pantryItemRepository.findByUserId(userId).stream()
                .map(item -> item.getIngredient().getId())
                .collect(Collectors.toSet());

        List<Recipe> recipes = recipeRepository.findAll();
        Map<Long, List<Rating>> ratings = recipeSummaryMapper.ratingsByRecipe(recipes);

        return recipes.stream()
                .map(recipe -> recipeSummaryMapper.toDto(recipe, ratings, missingIngredients(recipe, userIngredientIds)))
                .filter(dto -> dto.missingIngredients().size() <= MAX_MISSING_INGREDIENTS)
                .sorted(Comparator.comparingInt((RecipeSummaryDto dto) -> dto.missingIngredients().size()))
                .toList();
    }

    private record PopularRecipe(Recipe recipe, double average, int count) {}

    private List<String> missingIngredients(Recipe recipe, Set<Long> userIngredientIds) {
        return recipe.getIngredients().stream()
                .map(recipeIngredient -> recipeIngredient.getIngredient())
                .filter(ingredient -> !userIngredientIds.contains(ingredient.getId()))
                .map(ingredient -> ingredient.getName())
                .distinct()
                .toList();
    }
}