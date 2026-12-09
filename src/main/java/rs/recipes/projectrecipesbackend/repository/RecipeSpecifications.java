package rs.recipes.projectrecipesbackend.repository;

import org.springframework.data.jpa.domain.Specification;
import rs.recipes.projectrecipesbackend.domain.Recipe;

/** Reusable search conditions for recipes; the search combines them with and(). */
public final class RecipeSpecifications {

    private RecipeSpecifications() {
    }

    /** Recipe title contains the given text, ignoring upper/lower case. */
    public static Specification<Recipe> titleContains(String name) {
        return (root, query, cb) ->
                cb.like(cb.lower(root.get("title")), "%" + name.toLowerCase() + "%");
    }
}