package rs.recipes.projectrecipesbackend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import rs.recipes.projectrecipesbackend.domain.enums.PreparationType;
import rs.recipes.projectrecipesbackend.validation.ValidStepDuration;

@ValidStepDuration
public class RecipeStepRequest {

    @Size(max = 150, message = "Step title must be at most 150 characters.")
    private String title;

    @NotBlank(message = "Step description is required.")
    @Size(max = 5000, message = "Step description must be at most 5000 characters.")
    private String description;

    @NotNull(message = "Preparation type is required.")
    private PreparationType preparationType;

    @Positive(message = "Duration must be greater than zero.")
    private Integer durationMinutes;

    public RecipeStepRequest() {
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

    public PreparationType getPreparationType() {
        return preparationType;
    }

    public void setPreparationType(PreparationType preparationType) {
        this.preparationType = preparationType;
    }

    public Integer getDurationMinutes() {
        return durationMinutes;
    }

    public void setDurationMinutes(Integer durationMinutes) {
        this.durationMinutes = durationMinutes;
    }
}