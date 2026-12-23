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
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Encoding;
import org.springframework.http.MediaType;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.http.HttpStatus;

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

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @io.swagger.v3.oas.annotations.parameters.RequestBody(content = @Content(
            encoding = @Encoding(name = "recipe", contentType = MediaType.APPLICATION_JSON_VALUE)))
    public ResponseEntity<RecipeDetailsResponse> createRecipe(
            @AuthenticationPrincipal User currentUser,
            @Valid @RequestPart("recipe") CreateRecipeRequest request,
            @RequestPart("mainPhoto") MultipartFile mainPhoto,
            @RequestPart(value = "photos", required = false) List<MultipartFile> photos,
            @RequestPart(value = "video", required = false) MultipartFile video) {
        RecipeDetailsResponse created =
                recipeService.createRecipe(currentUser.getId(), request, mainPhoto, photos, video);
        return ResponseEntity.created(URI.create("/api/recipes/" + created.getId())).body(created);
    }

    @PostMapping(value = "/{id}/photos", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public RecipeDetailsResponse addPhotos(@AuthenticationPrincipal User currentUser,
                                           @PathVariable Long id,
                                           @RequestPart("photos") List<MultipartFile> photos) {
        return recipeService.addPhotos(id, currentUser.getId(), photos);
    }

    @PostMapping(value = "/{id}/video", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public RecipeDetailsResponse setVideo(@AuthenticationPrincipal User currentUser,
                                          @PathVariable Long id,
                                          @RequestPart(value = "video", required = false) MultipartFile video,
                                          @RequestParam(value = "videoUrl", required = false) String videoUrl) {
        return recipeService.setVideo(id, currentUser.getId(), video, videoUrl);
    }

    @GetMapping("/{id}")
    public RecipeDetailsResponse getRecipe(@PathVariable Long id) {
        return recipeService.getRecipe(id);
    }


    @PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @io.swagger.v3.oas.annotations.parameters.RequestBody(content = @Content(
            encoding = @Encoding(name = "recipe", contentType = MediaType.APPLICATION_JSON_VALUE)))
    public RecipeDetailsResponse updateRecipe(
            @AuthenticationPrincipal User currentUser,
            @PathVariable Long id,
            @Valid @RequestPart("recipe") UpdateRecipeRequest request,
            @RequestPart(value = "mainPhoto", required = false) MultipartFile mainPhoto,
            @RequestPart(value = "photos", required = false) List<MultipartFile> photos,
            @RequestPart(value = "video", required = false) MultipartFile video) {
        return recipeService.updateRecipe(id, currentUser.getId(), request, mainPhoto, photos, video);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteRecipe(@AuthenticationPrincipal User currentUser, @PathVariable Long id) {
        recipeService.deleteRecipe(id, currentUser.getId());
    }

}