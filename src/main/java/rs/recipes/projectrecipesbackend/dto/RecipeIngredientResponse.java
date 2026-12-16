package rs.recipes.projectrecipesbackend.dto;

public class RecipeIngredientResponse {

    private Long ingredientId;
    private String name;
    private Double quantity;
    private String unit;
    private String type;
    private String brand;
    private String textColor;

    public RecipeIngredientResponse(Long ingredientId, String name, Double quantity, String unit,
                                    String type, String brand, String textColor) {
        this.ingredientId = ingredientId;
        this.name = name;
        this.quantity = quantity;
        this.unit = unit;
        this.type = type;
        this.brand = brand;
        this.textColor = textColor;
    }

    public Long getIngredientId() {
        return ingredientId;
    }

    public String getName() {
        return name;
    }

    public Double getQuantity() {
        return quantity;
    }

    public String getUnit() {
        return unit;
    }

    public String getType() {
        return type;
    }

    public String getBrand() {
        return brand;
    }

    public String getTextColor() {
        return textColor;
    }
}
