package rs.recipes.projectrecipesbackend.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.util.ArrayList;
import java.util.List;

public class CreateRecipeRequest {

    @NotBlank(message = "Title is required.")
    @Size(max = 150, message = "Title must be at most 150 characters.")
    private String title;

    @NotNull(message = "Meal type is required.")
    private Long mealTypeId;

    @NotNull(message = "Dish type is required.")
    private Long dishTypeId;

    private List<Long> dietTypeIds = new ArrayList<>();

    @NotNull(message = "Number of servings is required.")
    @Min(value = 1, message = "Servings must be at least 1.")
    @Max(value = 100, message = "Servings must be at most 100.")
    private Integer servings;

    @NotNull(message = "Preparation time is required.")
    @Min(value = 1, message = "Preparation time must be at least 1 minute.")
    private Integer prepTimeMinutes;

    @Size(max = 5000, message = "Story must be at most 5000 characters.")
    private String story;

    @Valid
    private List<RecipeIngredientRequest> ingredients = new ArrayList<>();

    @Valid
    private List<RecipeStepRequest> steps = new ArrayList<>();

    @Size(max = 255, message = "Video link must be at most 255 characters.")
    private String videoUrl;

    @Valid
    private OriginDto origin;

    public CreateRecipeRequest() {
    }

    public String getTitle() {
        return title;
    }

    public List<RecipeStepRequest> getSteps() {
        return steps;
    }

    public void setSteps(List<RecipeStepRequest> steps) {
        this.steps = steps;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public Long getMealTypeId() {
        return mealTypeId;
    }

    public void setMealTypeId(Long mealTypeId) {
        this.mealTypeId = mealTypeId;
    }

    public Long getDishTypeId() {
        return dishTypeId;
    }

    public void setDishTypeId(Long dishTypeId) {
        this.dishTypeId = dishTypeId;
    }

    public List<Long> getDietTypeIds() {
        return dietTypeIds;
    }

    public void setDietTypeIds(List<Long> dietTypeIds) {
        this.dietTypeIds = dietTypeIds;
    }

    public Integer getServings() {
        return servings;
    }

    public void setServings(Integer servings) {
        this.servings = servings;
    }

    public Integer getPrepTimeMinutes() {
        return prepTimeMinutes;
    }

    public void setPrepTimeMinutes(Integer prepTimeMinutes) {
        this.prepTimeMinutes = prepTimeMinutes;
    }

    public String getStory() {
        return story;
    }

    public void setStory(String story) {
        this.story = story;
    }

    public List<RecipeIngredientRequest> getIngredients() {
        return ingredients;
    }

    public void setIngredients(List<RecipeIngredientRequest> ingredients) {
        this.ingredients = ingredients;
    }

    public String getVideoUrl() {
        return videoUrl;
    }

    public void setVideoUrl(String videoUrl) {
        this.videoUrl = videoUrl;
    }

    public OriginDto getOrigin() {
        return origin;
    }

    public void setOrigin(OriginDto origin) {
        this.origin = origin;
    }
}
