package rs.recipes.projectrecipesbackend.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import rs.recipes.projectrecipesbackend.domain.Image;
import rs.recipes.projectrecipesbackend.domain.Rating;
import rs.recipes.projectrecipesbackend.domain.Recipe;
import rs.recipes.projectrecipesbackend.domain.lookup.LookupEntity;
import rs.recipes.projectrecipesbackend.dto.AuthorDto;
import rs.recipes.projectrecipesbackend.dto.LookupDto;
import rs.recipes.projectrecipesbackend.dto.RecipeSummaryDto;
import rs.recipes.projectrecipesbackend.repository.RatingRepository;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/** Turns recipes into the short form shown on recipe cards (home page and search). */
@Component
@RequiredArgsConstructor
public class RecipeSummaryMapper {

    private final RatingRepository ratingRepository;

    /** Maps recipes to cards, keeping their order. */
    public List<RecipeSummaryDto> toDtos(List<Recipe> recipes) {
        Map<Long, List<Rating>> ratings = ratingsByRecipe(recipes);
        return recipes.stream()
                .map(recipe -> toDto(recipe, ratings, null))
                .toList();
    }

    /** Loads the ratings of all given recipes in one query, grouped by recipe id. */
    public Map<Long, List<Rating>> ratingsByRecipe(List<Recipe> recipes) {
        List<Long> ids = recipes.stream().map(Recipe::getId).toList();
        return ratingRepository.findByRecipeIdIn(ids).stream()
                .collect(Collectors.groupingBy(rating -> rating.getRecipe().getId()));
    }

    public RecipeSummaryDto toDto(Recipe recipe, Map<Long, List<Rating>> ratings, List<String> missing) {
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

    public static double average(List<Rating> ratings) {
        return ratings.stream().mapToInt(Rating::getValue).average().orElse(0);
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