package rs.recipes.projectrecipesbackend.dto;

import java.time.LocalDateTime;
import java.util.List;

public class RecipeDetailsResponse {

    private Long id;
    private String title;
    private AuthorDto author;
    private LookupDto mealType;
    private LookupDto dishType;
    private List<LookupDto> dietTypes;
    private List<LookupDto> allergens;
    private Integer servings;
    private Integer prepTimeMinutes;
    private String story;
    private String authorRegion;
    private List<RecipeIngredientResponse> ingredients;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private List<RecipeStepResponse> steps;
    private ImageDto mainImage;
    private List<ImageDto> images;
    private String videoUrl;
    private OriginDto origin;

    public RecipeDetailsResponse(Long id, String title, AuthorDto author, LookupDto mealType, LookupDto dishType,
                                 List<LookupDto> dietTypes, List<LookupDto> allergens, Integer servings,
                                 Integer prepTimeMinutes, String story, String authorRegion,
                                 List<RecipeIngredientResponse> ingredients,
                                 List<RecipeStepResponse> steps,
                                 ImageDto mainImage, List<ImageDto> images, String videoUrl, OriginDto origin,
                                 LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.title = title;
        this.author = author;
        this.mealType = mealType;
        this.dishType = dishType;
        this.dietTypes = dietTypes;
        this.allergens = allergens;
        this.servings = servings;
        this.prepTimeMinutes = prepTimeMinutes;
        this.story = story;
        this.authorRegion = authorRegion;
        this.ingredients = ingredients;
        this.steps = steps;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.mainImage = mainImage;
        this.images = images;
        this.videoUrl = videoUrl;
        this.origin = origin;
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public AuthorDto getAuthor() {
        return author;
    }

    public LookupDto getMealType() {
        return mealType;
    }

    public LookupDto getDishType() {
        return dishType;
    }

    public List<LookupDto> getDietTypes() {
        return dietTypes;
    }

    public List<LookupDto> getAllergens() {
        return allergens;
    }

    public Integer getServings() {
        return servings;
    }

    public Integer getPrepTimeMinutes() {
        return prepTimeMinutes;
    }

    public String getStory() {
        return story;
    }

    public String getAuthorRegion() {
        return authorRegion;
    }

    public List<RecipeIngredientResponse> getIngredients() {
        return ingredients;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public List<RecipeStepResponse> getSteps() {
        return steps;
    }

    public ImageDto getMainImage() {
        return mainImage;
    }

    public List<ImageDto> getImages() {
        return images;
    }

    public String getVideoUrl() {
        return videoUrl;
    }

    public OriginDto getOrigin() {
        return origin;
    }
}