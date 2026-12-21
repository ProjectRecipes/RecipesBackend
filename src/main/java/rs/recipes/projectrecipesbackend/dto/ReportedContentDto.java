package rs.recipes.projectrecipesbackend.dto;

/**
 * Preview of the reported content for the administrator (US-9.1).
 * {@code available} is false when the content no longer exists (for example, it was removed).
 */
public record ReportedContentDto(
        boolean available,
        /** Recipe title (for a comment: the recipe it belongs to). */
        String title,
        /** Comment text; empty for recipes and images. */
        String text,
        String authorUsername,
        String imageUrl,
        /** The recipe the content belongs to, for opening it. */
        Long recipeId) {

    public static ReportedContentDto removed() {
        return new ReportedContentDto(false, null, null, null, null, null);
    }
}
