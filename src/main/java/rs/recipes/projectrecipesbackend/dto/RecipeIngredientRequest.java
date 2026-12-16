package rs.recipes.projectrecipesbackend.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import rs.recipes.projectrecipesbackend.domain.enums.Measurement;

public class RecipeIngredientRequest {

    @NotNull(message = "Ingredient is required.")
    private Long ingredientId;

    @Positive(message = "Quantity must be greater than zero.")
    private Double quantity;

    private Measurement unit;

    public RecipeIngredientRequest() {
    }

    public Long getIngredientId() {
        return ingredientId;
    }

    public void setIngredientId(Long ingredientId) {
        this.ingredientId = ingredientId;
    }

    public Double getQuantity() {
        return quantity;
    }

    public void setQuantity(Double quantity) {
        this.quantity = quantity;
    }

    public Measurement getUnit() {
        return unit;
    }

    public void setUnit(Measurement unit) {
        this.unit = unit;
    }
}
