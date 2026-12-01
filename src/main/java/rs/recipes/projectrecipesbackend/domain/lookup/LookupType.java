package rs.recipes.projectrecipesbackend.domain.lookup;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.Arrays;

/** Lookup tables that the administrator can manage (US-3.2). */
public enum LookupType {
    MEAL_TYPES("meal-types"),
    DISH_TYPES("dish-types"),
    DIET_TYPES("diet-types"),
    INGREDIENT_CATEGORIES("ingredient-categories"),
    ALLERGENS("allergens");

    private final String path;

    LookupType(String path) {
        this.path = path;
    }

    public String getPath() {
        return path;
    }

    /** Converts the URL part (e.g. "meal-types") to a LookupType. */
    public static LookupType fromPath(String path) {
        return Arrays.stream(values())
                .filter(type -> type.path.equals(path))
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Unknown lookup type: " + path));
    }
}
