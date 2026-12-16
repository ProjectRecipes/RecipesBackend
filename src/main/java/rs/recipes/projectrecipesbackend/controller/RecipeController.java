package rs.recipes.projectrecipesbackend.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import rs.recipes.projectrecipesbackend.domain.User;
import rs.recipes.projectrecipesbackend.dto.*;
import rs.recipes.projectrecipesbackend.service.HomeService;
import rs.recipes.projectrecipesbackend.service.RecipeSearchService;
import rs.recipes.projectrecipesbackend.service.RecipeService;
import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/recipes")
@RequiredArgsConstructor
public class RecipeController {

    private final HomeService homeService;
    private final RecipeSearchService recipeSearchService;
    private final RecipeService recipeService;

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

    /** Only for logged-in users: the author is taken from the JWT. */
    @PostMapping
    public ResponseEntity<RecipeDetailsResponse> createRecipe(@AuthenticationPrincipal User currentUser,
                                                              @Valid @RequestBody CreateRecipeRequest request) {
        RecipeDetailsResponse created = recipeService.createRecipe(currentUser.getId(), request);
        return ResponseEntity.created(URI.create("/api/recipes/" + created.getId())).body(created);
    }

    /** Available to everyone, including guests. */
    @GetMapping("/{id}")
    public RecipeDetailsResponse getRecipe(@PathVariable Long id) {
        return recipeService.getRecipe(id);
    }


}