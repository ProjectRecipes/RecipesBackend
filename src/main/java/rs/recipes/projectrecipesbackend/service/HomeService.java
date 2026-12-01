package rs.recipes.projectrecipesbackend.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import rs.recipes.projectrecipesbackend.domain.Image;
import rs.recipes.projectrecipesbackend.domain.Rating;
import rs.recipes.projectrecipesbackend.domain.Recipe;
import rs.recipes.projectrecipesbackend.domain.lookup.LookupEntity;
import rs.recipes.projectrecipesbackend.dto.AuthorDto;
import rs.recipes.projectrecipesbackend.dto.LookupDto;
import rs.recipes.projectrecipesbackend.dto.RecipeSummaryDto;
import rs.recipes.projectrecipesbackend.repository.PantryItemRepository;
import rs.recipes.projectrecipesbackend.repository.RatingRepository;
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
    private final RatingRepository ratingRepository;
    private final PantryItemRepository pantryItemRepository;

    /** Recipes rated in the last 30 days, best average first (ties: more ratings first). */
    @Transactional(readOnly = true)
    public List<RecipeSummaryDto> getPopularRecipes() {
        List<Recipe> recipes = recipeRepository.findAll();
        Map<Long, List<Rating>> ratings = ratingsByRecipe(recipes);
        LocalDateTime since = LocalDateTime.now().minusDays(POPULAR_PERIOD_DAYS);

        List<PopularRecipe> popular = new ArrayList<>();
        for (Recipe recipe : recipes) {
            List<Rating> recent = ratings.getOrDefault(recipe.getId(), List.of()).stream()
                    .filter(rating -> !rating.getCreatedAt().isBefore(since))
                    .toList();
            if (!recent.isEmpty()) {
                popular.add(new PopularRecipe(recipe, average(recent), recent.size()));
            }
        }

        popular.sort(Comparator.comparingDouble(PopularRecipe::average).reversed()
                .thenComparing(Comparator.comparingInt(PopularRecipe::count).reversed()));

        return popular.stream()
                .map(p -> toDto(p.recipe(), ratings, null))
                .toList();
    }

    /** All recipes, newest first. */
    @Transactional(readOnly = true)
    public List<RecipeSummaryDto> getNewestRecipes() {
        List<Recipe> recipes = recipeRepository.findAllByOrderByCreatedAtDesc();
        Map<Long, List<Rating>> ratings = ratingsByRecipe(recipes);
        return recipes.stream()
                .map(recipe -> toDto(recipe, ratings, null))
                .toList();
    }

    /** Recipes the user can cook from their ingredients: at most 2 missing, fewest missing first. */
    @Transactional(readOnly = true)
    public List<RecipeSummaryDto> getCookableRecipes(Long userId) {
        Set<Long> userIngredientIds = pantryItemRepository.findByUserId(userId).stream()
                .map(item -> item.getIngredient().getId())
                .collect(Collectors.toSet());

        List<Recipe> recipes = recipeRepository.findAll();
        Map<Long, List<Rating>> ratings = ratingsByRecipe(recipes);

        return recipes.stream()
                .map(recipe -> toDto(recipe, ratings, missingIngredients(recipe, userIngredientIds)))
                .filter(dto -> dto.missingIngredients().size() <= MAX_MISSING_INGREDIENTS)
                .sorted(Comparator.comparingInt((RecipeSummaryDto dto) -> dto.missingIngredients().size()))
                .toList();
    }

    private record PopularRecipe(Recipe recipe, double average, int count) {}

    private Map<Long, List<Rating>> ratingsByRecipe(List<Recipe> recipes) {
        List<Long> ids = recipes.stream().map(Recipe::getId).toList();
        return ratingRepository.findByRecipeIdIn(ids).stream()
                .collect(Collectors.groupingBy(rating -> rating.getRecipe().getId()));
    }

    private List<String> missingIngredients(Recipe recipe, Set<Long> userIngredientIds) {
        return recipe.getIngredients().stream()
                .map(recipeIngredient -> recipeIngredient.getIngredient())
                .filter(ingredient -> !userIngredientIds.contains(ingredient.getId()))
                .map(ingredient -> ingredient.getName())
                .distinct()
                .toList();
    }

    private static double average(List<Rating> ratings) {
        return ratings.stream().mapToInt(Rating::getValue).average().orElse(0);
    }

    private RecipeSummaryDto toDto(Recipe recipe, Map<Long, List<Rating>> ratings, List<String> missing) {
        List<Rating> all = ratings.getOrDefault(recipe.getId(), List.of());
        return new RecipeSummaryDto(
                recipe.getId(),
                recipe.getTitle(),
                new AuthorDto(recipe.getAuthor().getId(), recipe.getAuthor().getUsername()),
                toLookup(recipe.getMealType()),
                toLookup(recipe.getDishType()),
                recipe.getDietTypes().stream().map(this::toLookup)
                        .sorted(Comparator.comparing(LookupDto::id)).toList(),
                allergens(recipe),
                recipe.getServings(),
                recipe.getPrepTimeMinutes(),
                imageUrl(recipe.getMainImage()),
                all.isEmpty() ? null : average(all),
                all.size(),
                recipe.getCreatedAt(),
                missing);
    }

    /** A recipe's allergens are the allergens of its ingredients. */
    private List<LookupDto> allergens(Recipe recipe) {
        return recipe.getIngredients().stream()
                .flatMap(recipeIngredient -> recipeIngredient.getIngredient().getAllergens().stream())
                .map(this::toLookup)
                .distinct()
                .sorted(Comparator.comparing(LookupDto::id))
                .toList();
    }

    private LookupDto toLookup(LookupEntity entity) {
        return new LookupDto(entity.getId(), entity.getName());
    }

    private String imageUrl(Image image) {
        if (image == null) {
            return null;
        }
        return ServletUriComponentsBuilder.fromCurrentContextPath().path(image.getPath()).toUriString();
    }
}