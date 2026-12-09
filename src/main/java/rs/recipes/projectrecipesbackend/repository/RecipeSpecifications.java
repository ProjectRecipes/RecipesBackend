package rs.recipes.projectrecipesbackend.repository;

import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;
import org.springframework.data.jpa.domain.Specification;
import rs.recipes.projectrecipesbackend.domain.Recipe;
import rs.recipes.projectrecipesbackend.domain.RecipeIngredient;
import rs.recipes.projectrecipesbackend.domain.RecipeStep;
import rs.recipes.projectrecipesbackend.domain.enums.PreparationType;

import java.util.List;

/** Reusable search conditions for recipes; the search combines them with and(). */
public final class RecipeSpecifications {

    private RecipeSpecifications() {
    }

    /** Recipe title contains the given text, ignoring upper/lower case. */
    public static Specification<Recipe> titleContains(String name) {
        return (root, query, cb) ->
                cb.like(cb.lower(root.get("title")), "%" + name.toLowerCase() + "%");
    }

    /** Dish type is one of the selected (e.g. soup or sandwich). */
    public static Specification<Recipe> dishTypeIn(List<Long> dishTypeIds) {
        return (root, query, cb) -> root.get("dishType").get("id").in(dishTypeIds);
    }

    /** Meal type is one of the selected (e.g. breakfast or lunch). */
    public static Specification<Recipe> mealTypeIn(List<Long> mealTypeIds) {
        return (root, query, cb) -> root.get("mealType").get("id").in(mealTypeIds);
    }

    /** Recipe has this diet type. The search adds one per selected diet, so a recipe must have all of them. */
    public static Specification<Recipe> hasDietType(Long dietTypeId) {
        return (root, query, cb) -> {
            Subquery<Long> sub = query.subquery(Long.class);
            Root<Recipe> recipe = sub.from(Recipe.class);
            Join<Object, Object> diet = recipe.join("dietTypes");
            sub.select(recipe.get("id"))
                    .where(cb.equal(recipe, root), cb.equal(diet.get("id"), dietTypeId));
            return cb.exists(sub);
        };
    }

    /** At least one step uses one of the selected preparation types (e.g. baking). */
    public static Specification<Recipe> hasPreparationType(List<PreparationType> types) {
        return (root, query, cb) -> {
            Subquery<Long> sub = query.subquery(Long.class);
            Root<RecipeStep> step = sub.from(RecipeStep.class);
            sub.select(step.get("id"))
                    .where(cb.equal(step.get("recipe"), root), step.get("preparationType").in(types));
            return cb.exists(sub);
        };
    }

    /** Preparation time is at least the given number of minutes. */
    public static Specification<Recipe> prepTimeAtLeast(Integer minutes) {
        return (root, query, cb) -> cb.greaterThanOrEqualTo(root.get("prepTimeMinutes"), minutes);
    }

    /** Preparation time is at most the given number of minutes. */
    public static Specification<Recipe> prepTimeAtMost(Integer minutes) {
        return (root, query, cb) -> cb.lessThanOrEqualTo(root.get("prepTimeMinutes"), minutes);
    }

    /** No ingredient of the recipe contains any of the selected allergens. */
    public static Specification<Recipe> withoutAllergens(List<Long> allergenIds) {
        return (root, query, cb) -> {
            Subquery<Long> sub = query.subquery(Long.class);
            Root<RecipeIngredient> recipeIngredient = sub.from(RecipeIngredient.class);
            Join<Object, Object> allergen = recipeIngredient.join("ingredient").join("allergens");
            sub.select(recipeIngredient.get("id"))
                    .where(cb.equal(recipeIngredient.get("recipe"), root), allergen.get("id").in(allergenIds));
            return cb.not(cb.exists(sub));
        };
    }
}