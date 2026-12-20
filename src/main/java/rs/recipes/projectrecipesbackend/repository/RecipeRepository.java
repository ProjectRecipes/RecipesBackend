package rs.recipes.projectrecipesbackend.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;
import rs.recipes.projectrecipesbackend.domain.Recipe;

import java.util.List;

@Repository
public interface RecipeRepository extends JpaRepository<Recipe, Long>,
        JpaSpecificationExecutor<Recipe> {
    long countByAuthorId(Long authorId);
    List<Recipe> findAllByOrderByCreatedAtDesc();
    Page<Recipe> findByAuthorId(Long authorId, Pageable pageable);

}