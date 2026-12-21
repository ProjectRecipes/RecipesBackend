package rs.recipes.projectrecipesbackend.service;

import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import rs.recipes.projectrecipesbackend.domain.enums.ReportTargetType;
import rs.recipes.projectrecipesbackend.repository.CommentRepository;
import rs.recipes.projectrecipesbackend.repository.RecipeRepository;

/**
 * Removes reported content after the administrator accepts a report (US-9.1).
 * Rows in other tables that point to the content are removed first, so the database
 * does not refuse the delete.
 */
@Component
@RequiredArgsConstructor
public class ReportedContentRemover {

    private final EntityManager entityManager;
    private final RecipeRepository recipeRepository;
    private final CommentRepository commentRepository;

    @Transactional
    public void remove(ReportTargetType type, Long id) {
        switch (type) {
            case RECIPE -> removeRecipe(id);
            case COMMENT -> commentRepository.findById(id).ifPresent(commentRepository::delete);
            case IMAGE -> removeImage(id);
        }
    }

    /** Ingredients, steps and images are removed with the recipe (cascade); ratings, comments and favorites first. */
    private void removeRecipe(Long id) {
        execute("UPDATE recipes SET original_recipe_id = NULL WHERE original_recipe_id = :id", id);
        execute("DELETE FROM favorite_recipes WHERE recipe_id = :id", id);
        execute("DELETE FROM ratings WHERE recipe_id = :id", id);
        execute("DELETE FROM comment_images WHERE comment_id IN (SELECT c.id FROM comments c WHERE c.recipe_id = :id)", id);
        execute("UPDATE comments SET parent_id = NULL WHERE recipe_id = :id", id);
        execute("DELETE FROM comments WHERE recipe_id = :id", id);
        recipeRepository.findById(id).ifPresent(recipeRepository::delete);
    }

    /** An image can be the main recipe image or belong to a recipe, a step or a comment. */
    private void removeImage(Long id) {
        execute("UPDATE recipes SET main_image_id = NULL WHERE main_image_id = :id", id);
        execute("DELETE FROM recipe_images WHERE image_id = :id", id);
        execute("DELETE FROM recipe_step_images WHERE image_id = :id", id);
        execute("DELETE FROM comment_images WHERE image_id = :id", id);
        execute("DELETE FROM images WHERE id = :id", id);
    }

    private void execute(String sql, Long id) {
        entityManager.createNativeQuery(sql).setParameter("id", id).executeUpdate();
    }
}
