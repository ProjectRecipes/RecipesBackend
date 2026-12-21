package rs.recipes.projectrecipesbackend.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import rs.recipes.projectrecipesbackend.domain.*;
import rs.recipes.projectrecipesbackend.domain.lookup.DietType;
import rs.recipes.projectrecipesbackend.domain.lookup.LookupEntity;
import rs.recipes.projectrecipesbackend.dto.*;
import rs.recipes.projectrecipesbackend.repository.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.util.Comparator;
import java.util.HashSet;
import java.util.List;

@Service
public class RecipeService {

    @Autowired
    private RecipeRepository recipeRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private MealTypeRepository mealTypeRepository;

    @Autowired
    private DishTypeRepository dishTypeRepository;

    @Autowired
    private DietTypeRepository dietTypeRepository;

    @Autowired
    private IngredientRepository ingredientRepository;

    @Autowired
    private FileStorageService fileStorageService;

    @Transactional
    public RecipeDetailsResponse createRecipe(Long authorId, CreateRecipeRequest request,
                                              MultipartFile mainPhoto, List<MultipartFile> photos, MultipartFile video) {
        User author = userRepository.findById(authorId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found."));

        Recipe recipe = new Recipe();
        recipe.setTitle(request.getTitle().trim());
        recipe.setAuthor(author);
        recipe.setAuthorRegion(author.getRegion());
        recipe.setMealType(mealTypeRepository.findById(request.getMealTypeId())
                .orElseThrow(() -> badRequest("Meal type does not exist.")));
        recipe.setDishType(dishTypeRepository.findById(request.getDishTypeId())
                .orElseThrow(() -> badRequest("Dish type does not exist.")));
        recipe.setDietTypes(loadDietTypes(request.getDietTypeIds()));
        recipe.setServings(request.getServings());
        recipe.setPrepTimeMinutes(request.getPrepTimeMinutes());
        recipe.setStory(blankToNull(request.getStory()));

        if (request.getIngredients() != null) {
            for (RecipeIngredientRequest item : request.getIngredients()) {
                Ingredient ingredient = ingredientRepository.findById(item.getIngredientId())
                        .orElseThrow(() -> badRequest("Ingredient with id " + item.getIngredientId() + " does not exist."));

                RecipeIngredient recipeIngredient = new RecipeIngredient();
                recipeIngredient.setIngredient(ingredient);
                recipeIngredient.setQuantity(item.getQuantity());
                if (item.getUnit() != null) {
                    recipeIngredient.setUnit(item.getUnit());
                } else if (item.getQuantity() != null) {
                    recipeIngredient.setUnit(ingredient.getUnit());
                }
                recipe.addIngredient(recipeIngredient);
            }
        }

        if (request.getSteps() != null) {
            int order = 1;
            for (RecipeStepRequest item : request.getSteps()) {
                RecipeStep step = new RecipeStep();
                step.setStepOrder(order++);
                step.setTitle(blankToNull(item.getTitle()));
                step.setDescription(item.getDescription().trim());
                step.setPreparationType(item.getPreparationType());
                step.setDurationMinutes(item.getDurationMinutes());
                recipe.addStep(step);
            }
        }

        recipe.setOrigin(toOrigin(request.getOrigin()));

        List<MultipartFile> extraPhotos = withoutEmpty(photos);
        fileStorageService.validateImage(mainPhoto);
        extraPhotos.forEach(fileStorageService::validateImage);
        recipe.setVideoUrl(resolveVideo(video, request.getVideoUrl()));
        recipe.setMainImage(storePhoto(mainPhoto, author));
        extraPhotos.forEach(photo -> recipe.getImages().add(storePhoto(photo, author)));

        recipeRepository.saveAndFlush(recipe);
        return toDetails(recipe);
    }

    @Transactional(readOnly = true)
    public RecipeDetailsResponse getRecipe(Long id) {
        Recipe recipe = recipeRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Recipe not found."));
        return toDetails(recipe);
    }

    private HashSet<DietType> loadDietTypes(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return new HashSet<>();
        }
        HashSet<Long> uniqueIds = new HashSet<>(ids);
        List<DietType> found = dietTypeRepository.findAllById(uniqueIds);
        if (found.size() != uniqueIds.size()) {
            throw badRequest("One or more diet types do not exist.");
        }
        return new HashSet<>(found);
    }

    private RecipeDetailsResponse toDetails(Recipe recipe) {
        return new RecipeDetailsResponse(
                recipe.getId(),
                recipe.getTitle(),
                new AuthorDto(recipe.getAuthor().getId(), recipe.getAuthor().getUsername()),
                toLookup(recipe.getMealType()),
                toLookup(recipe.getDishType()),
                recipe.getDietTypes().stream()
                        .map(this::toLookup)
                        .sorted(Comparator.comparing(LookupDto::id))
                        .toList(),
                allergens(recipe),
                recipe.getServings(),
                recipe.getPrepTimeMinutes(),
                recipe.getStory(),
                recipe.getAuthorRegion(),
                recipe.getIngredients().stream().map(this::toIngredientResponse).toList(),
                recipe.getSteps().stream()
                        .sorted(Comparator.comparing(RecipeStep::getStepOrder))
                        .map(this::toStepResponse)
                        .toList(),
                toImageDto(recipe.getMainImage()),
                recipe.getImages().stream().map(this::toImageDto).toList(),
                fullUrl(recipe.getVideoUrl()),
                toOriginDto(recipe.getOrigin()),
                recipe.getCreatedAt(),
                recipe.getUpdatedAt());
    }

    private List<LookupDto> allergens(Recipe recipe) {
        return recipe.getIngredients().stream()
                .flatMap(recipeIngredient -> recipeIngredient.getIngredient().getAllergens().stream())
                .map(this::toLookup)
                .distinct()
                .sorted(Comparator.comparing(LookupDto::id))
                .toList();
    }

    private RecipeIngredientResponse toIngredientResponse(RecipeIngredient recipeIngredient) {
        Ingredient ingredient = recipeIngredient.getIngredient();
        return new RecipeIngredientResponse(
                ingredient.getId(),
                ingredient.getName(),
                recipeIngredient.getQuantity(),
                recipeIngredient.getUnit() != null ? recipeIngredient.getUnit().name() : null,
                ingredient.getType().name(),
                ingredient.getBrand(),
                ingredient.getTextColor());
    }

    private LookupDto toLookup(LookupEntity entity) {
        return new LookupDto(entity.getId(), entity.getName());
    }

    private static ResponseStatusException badRequest(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    private RecipeStepResponse toStepResponse(RecipeStep step) {
        return new RecipeStepResponse(
                step.getStepOrder(),
                step.getTitle(),
                step.getDescription(),
                step.getPreparationType().name(),
                step.getDurationMinutes());
    }

    @Transactional
    public RecipeDetailsResponse addPhotos(Long recipeId, Long userId, List<MultipartFile> photos) {
        Recipe recipe = getOwnRecipe(recipeId, userId);
        List<MultipartFile> newPhotos = withoutEmpty(photos);
        if (newPhotos.isEmpty()) {
            throw badRequest("At least one photo is required.");
        }
        newPhotos.forEach(fileStorageService::validateImage);
        newPhotos.forEach(photo -> recipe.getImages().add(storePhoto(photo, recipe.getAuthor())));
        recipeRepository.flush(); // the new photos get their ids before they are returned
        return toDetails(recipe);
    }

    @Transactional
    public RecipeDetailsResponse setVideo(Long recipeId, Long userId, MultipartFile video, String videoUrl) {
        Recipe recipe = getOwnRecipe(recipeId, userId);
        String resolved = resolveVideo(video, videoUrl);
        if (resolved == null) {
            throw badRequest("Send a video file or a video link.");
        }
        recipe.setVideoUrl(resolved);
        return toDetails(recipe);
    }

    private Recipe getOwnRecipe(Long recipeId, Long userId) {
        Recipe recipe = recipeRepository.findById(recipeId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Recipe not found."));
        if (!recipe.getAuthor().getId().equals(userId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only the author can add media to this recipe.");
        }
        return recipe;
    }

    private String resolveVideo(MultipartFile file, String link) {
        boolean hasFile = file != null && !file.isEmpty();
        String url = blankToNull(link);
        if (hasFile && url != null) {
            throw badRequest("Send either a video file or a video link, not both.");
        }
        if (hasFile) {
            fileStorageService.validateVideo(file);
            return fileStorageService.store(file, "recipe-videos");
        }
        if (url != null && (url.length() > 255 || !url.matches("https?://\\S+"))) {
            throw badRequest("Video link must start with http:// or https:// and have at most 255 characters.");
        }
        return url;
    }

    private Image storePhoto(MultipartFile file, User uploadedBy) {
        Image image = new Image();
        image.setPath(fileStorageService.store(file, "recipe-photos"));
        image.setContentType(file.getContentType());
        image.setSize(file.getSize());
        image.setUploadedBy(uploadedBy);
        return image;
    }

    private static List<MultipartFile> withoutEmpty(List<MultipartFile> files) {
        return files == null ? List.of() : files.stream().filter(file -> !file.isEmpty()).toList();
    }

    private Origin toOrigin(OriginDto dto) {
        if (dto == null) {
            return null;
        }
        String country = blankToNull(dto.getCountry());
        String region = blankToNull(dto.getRegion());
        String city = blankToNull(dto.getCity());
        boolean hasPlace = country != null || region != null || city != null;
        boolean hasLatitude = dto.getLatitude() != null;
        boolean hasLongitude = dto.getLongitude() != null;

        if (!hasPlace && !hasLatitude && !hasLongitude) {
            return null; // the form was left empty
        }
        if (!hasPlace) {
            throw badRequest("Origin must have a country, region or city.");
        }
        if (hasLatitude != hasLongitude) {
            throw badRequest("Origin needs both latitude and longitude, or neither.");
        }

        Origin origin = new Origin();
        origin.setCountry(country);
        origin.setRegion(region);
        origin.setCity(city);
        origin.setLatitude(dto.getLatitude());
        origin.setLongitude(dto.getLongitude());
        return origin;
    }

    private OriginDto toOriginDto(Origin origin) {
        return origin == null ? null : new OriginDto(origin.getCountry(), origin.getRegion(), origin.getCity(),
                origin.getLatitude(), origin.getLongitude());
    }

    private ImageDto toImageDto(Image image) {
        return image == null ? null : new ImageDto(image.getId(), fullUrl(image.getPath()));
    }

    private String fullUrl(String path) {
        if (path == null || !path.startsWith("/uploads/")) {
            return path;
        }
        return ServletUriComponentsBuilder.fromCurrentContextPath().path(path).toUriString();
    }

}