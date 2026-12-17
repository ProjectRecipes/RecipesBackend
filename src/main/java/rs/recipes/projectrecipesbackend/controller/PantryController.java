package rs.recipes.projectrecipesbackend.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import rs.recipes.projectrecipesbackend.domain.User;
import rs.recipes.projectrecipesbackend.dto.PantryItemDto;
import rs.recipes.projectrecipesbackend.dto.PantryItemRequest;
import rs.recipes.projectrecipesbackend.service.PantryService;

import java.util.List;

/** The logged-in user's ingredient list (US-10). */
@RestController
@RequestMapping("/api/pantry")
@RequiredArgsConstructor
public class PantryController {

    private final PantryService pantryService;

    @GetMapping
    public List<PantryItemDto> getMine(@AuthenticationPrincipal User currentUser) {
        return pantryService.getMine(currentUser.getId());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PantryItemDto add(@AuthenticationPrincipal User currentUser,
                             @Valid @RequestBody PantryItemRequest request) {
        return pantryService.add(currentUser, request);
    }

    @PutMapping("/{id}")
    public PantryItemDto update(@AuthenticationPrincipal User currentUser, @PathVariable Long id,
                                @Valid @RequestBody PantryItemRequest request) {
        return pantryService.update(currentUser.getId(), id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@AuthenticationPrincipal User currentUser, @PathVariable Long id) {
        pantryService.delete(currentUser.getId(), id);
    }
}