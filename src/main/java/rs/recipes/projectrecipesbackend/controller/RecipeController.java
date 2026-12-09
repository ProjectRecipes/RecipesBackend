package rs.recipes.projectrecipesbackend.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import rs.recipes.projectrecipesbackend.domain.User;
import rs.recipes.projectrecipesbackend.dto.PageDto;
import rs.recipes.projectrecipesbackend.dto.RecipeSearchFilter;
import rs.recipes.projectrecipesbackend.dto.RecipeSummaryDto;
import rs.recipes.projectrecipesbackend.service.HomeService;
import rs.recipes.projectrecipesbackend.service.RecipeSearchService;

import java.util.List;

@RestController
@RequestMapping("/api/recipes")
@RequiredArgsConstructor
public class RecipeController {

    private final HomeService homeService;
    private final RecipeSearchService recipeSearchService;

    /** Available to everyone, including guests. */
    @GetMapping("/popular")
    public List<RecipeSummaryDto> getPopularRecipes() {
        return homeService.getPopularRecipes();
    }

    /** Available to everyone, including guests. */
    @GetMapping("/newest")
    public List<RecipeSummaryDto> getNewestRecipes() {
        return homeService.getNewestRecipes();
    }

    /** Only for logged-in users: uses the ingredients of the current user. */
    @GetMapping("/cookable")
    public List<RecipeSummaryDto> getCookableRecipes(@AuthenticationPrincipal User currentUser) {
        return homeService.getCookableRecipes(currentUser.getId());
    }

    /** Available to everyone. Example: /api/recipes/search?name=pan&dishTypeIds=1,2&maxPrepTime=30&page=0 */
    @GetMapping("/search")
    public PageDto<RecipeSummaryDto> searchRecipes(
            RecipeSearchFilter filter,
            @PageableDefault(size = 12, sort = "title") Pageable pageable) {
        return recipeSearchService.search(filter, pageable);
    }
}