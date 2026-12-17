package rs.recipes.projectrecipesbackend.dto;

public class RecipeStepResponse {

    private Integer stepOrder;
    private String title;
    private String description;
    private String preparationType;
    private Integer durationMinutes;

    public RecipeStepResponse(Integer stepOrder, String title, String description,
                              String preparationType, Integer durationMinutes) {
        this.stepOrder = stepOrder;
        this.title = title;
        this.description = description;
        this.preparationType = preparationType;
        this.durationMinutes = durationMinutes;
    }

    public RecipeStepResponse() {
    }

    public Integer getStepOrder() {
        return stepOrder;
    }

    public void setStepOrder(Integer stepOrder) {
        this.stepOrder = stepOrder;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getPreparationType() {
        return preparationType;
    }

    public void setPreparationType(String preparationType) {
        this.preparationType = preparationType;
    }

    public Integer getDurationMinutes() {
        return durationMinutes;
    }

    public void setDurationMinutes(Integer durationMinutes) {
        this.durationMinutes = durationMinutes;
    }
}