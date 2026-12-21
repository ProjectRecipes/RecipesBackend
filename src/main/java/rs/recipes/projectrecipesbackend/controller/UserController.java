package rs.recipes.projectrecipesbackend.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import rs.recipes.projectrecipesbackend.domain.User;
import rs.recipes.projectrecipesbackend.dto.PageDto;
import rs.recipes.projectrecipesbackend.dto.RecipeSummaryDto;
import rs.recipes.projectrecipesbackend.dto.UpdateProfileRequest;
import rs.recipes.projectrecipesbackend.dto.UserProfileDto;
import rs.recipes.projectrecipesbackend.service.UserService;

import java.io.IOException;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/{username}")
    public UserProfileDto getProfile(@PathVariable String username) {
        return userService.getProfile(username);
    }

    @PutMapping("/me")
    public UserProfileDto updateMyProfile(@AuthenticationPrincipal User currentUser,
                                          @Valid @RequestBody UpdateProfileRequest request) {
        return userService.updateMyProfile(currentUser.getId(), request);
    }

    @PostMapping(value = "/me/profile-image", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public UserProfileDto uploadProfileImage(@AuthenticationPrincipal User currentUser,
                                             @RequestParam("file") MultipartFile file) throws IOException {
        return userService.uploadProfileImage(currentUser.getId(), file);
    }

    @GetMapping("/{username}/recipes")
    public PageDto<RecipeSummaryDto> getUserRecipes(
            @PathVariable String username,
            @PageableDefault(size = 12, sort = {"createdAt", "id"}, direction = Sort.Direction.DESC) Pageable pageable) {
        return userService.getUserRecipes(username, pageable);
    }

}