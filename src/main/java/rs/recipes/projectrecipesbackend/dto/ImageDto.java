package rs.recipes.projectrecipesbackend.dto;

public class ImageDto {

    private Long id;
    private String url;

    public ImageDto(Long id, String url) {
        this.id = id;
        this.url = url;
    }

    public Long getId() {
        return id;
    }

    public String getUrl() {
        return url;
    }
}