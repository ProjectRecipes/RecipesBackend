package rs.recipes.projectrecipesbackend.service;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import rs.recipes.projectrecipesbackend.domain.Recipe;
import rs.recipes.projectrecipesbackend.domain.User;
import rs.recipes.projectrecipesbackend.domain.enums.Role;
import rs.recipes.projectrecipesbackend.dto.*;
import rs.recipes.projectrecipesbackend.repository.RecipeRepository;
import rs.recipes.projectrecipesbackend.repository.RegionRepository;
import rs.recipes.projectrecipesbackend.repository.UserRepository;

import java.io.IOException;
import java.nio.file.*;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserService {

    private static final Set<String> ALLOWED_EXTENSIONS = Set.of("png", "jpg", "jpeg", "webp", "gif");
    private static final String PROFILE_IMAGES_DIR = "profile-images";

    private static final long MAX_IMAGE_SIZE = 5 * 1024 * 1024;

    private final UserRepository userRepository;
    private final RecipeRepository recipeRepository;
    private final RegionRepository regionRepository;
    private final RecipeSummaryMapper recipeSummaryMapper;

    @Value("${app.upload-dir}")
    private String uploadDir;

    @Transactional(readOnly = true)
    public UserProfileDto getProfile(String username) {
        User user = userRepository.findByUsername(username);
        if (user == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found");
        }
        return toDto(user);
    }

    @Transactional(readOnly = true)
    public PageDto<RecipeSummaryDto> getUserRecipes(String username, Pageable pageable) {
        User user = userRepository.findByUsername(username);
        if (user == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found");
        }

        Page<Recipe> page = recipeRepository.findByAuthorId(user.getId(), pageable);
        List<RecipeSummaryDto> content = recipeSummaryMapper.toDtos(page.getContent());

        return new PageDto<>(content, page.getNumber(), page.getSize(),
                page.getTotalElements(), page.getTotalPages());
    }

    @Transactional
    public UserProfileDto updateMyProfile(Long userId, UpdateProfileRequest request) {
        User user = getById(userId);
        String region = blankToNull(request.region());
        if (region != null && !regionRepository.existsByName(region)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unknown region");
        }
        user.setRegion(region);
        user.setBio(blankToNull(request.bio()));
        return toDto(user);
    }

    @Transactional
    public UserProfileDto uploadProfileImage(Long userId, MultipartFile file) throws IOException {
        String contentType = file.getContentType();
        String extension = StringUtils.getFilenameExtension(file.getOriginalFilename());
        if (file.isEmpty() || contentType == null || !contentType.startsWith("image/")
                || extension == null || !ALLOWED_EXTENSIONS.contains(extension.toLowerCase())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "File must be a PNG, JPG, WebP or GIF image");
        }

        if (file.getSize() > MAX_IMAGE_SIZE) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Image must be 5 MB or smaller");
        }

        User user = getById(userId);
        Path dir = Paths.get(uploadDir, PROFILE_IMAGES_DIR).toAbsolutePath();
        Files.createDirectories(dir);
        String fileName = UUID.randomUUID() + "." + extension.toLowerCase();
        Files.copy(file.getInputStream(), dir.resolve(fileName), StandardCopyOption.REPLACE_EXISTING);

        deleteFile(user.getProfileImage());
        user.setProfileImage("/uploads/" + PROFILE_IMAGES_DIR + "/" + fileName);
        return toDto(user);
    }

    private User getById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
    }

    private UserProfileDto toDto(User user) {
        String imageUrl = user.getProfileImage() == null ? null
                : ServletUriComponentsBuilder.fromCurrentContextPath().path(user.getProfileImage()).toUriString();
        return new UserProfileDto(user.getId(), user.getUsername(), imageUrl, user.getRegion(), user.getBio(),
                recipeRepository.countByAuthorId(user.getId()));
    }

    private void deleteFile(String storedPath) {
        if (storedPath == null) {
            return;
        }
        try {
            String relative = storedPath.replaceFirst("^/uploads/", "");
            Files.deleteIfExists(Paths.get(uploadDir).toAbsolutePath().resolve(relative));
        } catch (IOException ignored) {
        }
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    @Transactional(readOnly = true)
    public List<AdminUserDto> getAllUsers() {
        return userRepository.findAll(Sort.by("username")).stream()
                .map(this::toAdminDto)
                .toList();
    }

    @Transactional
    public AdminUserDto grantAdminRole(Long userId) {
        User user = getById(userId);
        if (!user.isEnabled()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "User has not activated the account yet.");
        }
        if (user.getRole() == Role.ADMIN) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "User is already an administrator.");
        }
        user.setRole(Role.ADMIN);
        return toAdminDto(user);
    }

    private AdminUserDto toAdminDto(User user) {
        return new AdminUserDto(user.getId(), user.getUsername(), user.getEmail(),
                user.getRole().name(), user.isEnabled());
    }
}