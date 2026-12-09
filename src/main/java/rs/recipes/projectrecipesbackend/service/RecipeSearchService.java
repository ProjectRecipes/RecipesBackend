package rs.recipes.projectrecipesbackend.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import rs.recipes.projectrecipesbackend.domain.Recipe;
import rs.recipes.projectrecipesbackend.dto.PageDto;
import rs.recipes.projectrecipesbackend.dto.RecipeSummaryDto;
import rs.recipes.projectrecipesbackend.repository.RecipeRepository;
import rs.recipes.projectrecipesbackend.repository.RecipeSpecifications;

import java.util.List;

/** Recipe search (functionality 6). */
@Service
@RequiredArgsConstructor
public class RecipeSearchService {

    private final RecipeRepository recipeRepository;
    private final RecipeSummaryMapper recipeSummaryMapper;

    /** Recipes whose title contains the name (case-insensitive); no name returns all recipes. */
    @Transactional(readOnly = true)
    public PageDto<RecipeSummaryDto> search(String name, Pageable pageable) {
        Specification<Recipe> spec = Specification.unrestricted();
        if (name != null && !name.isBlank()) {
            spec = spec.and(RecipeSpecifications.titleContains(name.trim()));
        }

        Page<Recipe> page = recipeRepository.findAll(spec, pageable);
        List<RecipeSummaryDto> content = recipeSummaryMapper.toDtos(page.getContent());

        return new PageDto<>(content, page.getNumber(), page.getSize(),
                page.getTotalElements(), page.getTotalPages());
    }
}