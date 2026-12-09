package rs.recipes.projectrecipesbackend.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import rs.recipes.projectrecipesbackend.domain.User;
import rs.recipes.projectrecipesbackend.domain.enums.ProposalStatus;
import rs.recipes.projectrecipesbackend.dto.CategoryProposalDto;
import rs.recipes.projectrecipesbackend.dto.CategoryProposalRequest;
import rs.recipes.projectrecipesbackend.service.CategoryProposalService;

import java.util.List;

/** Proposals for new ingredient categories (US-3.3). */
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class CategoryProposalController {

    private final CategoryProposalService proposalService;

    @PostMapping("/category-proposals")
    @ResponseStatus(HttpStatus.CREATED)
    public CategoryProposalDto create(@AuthenticationPrincipal User currentUser,
                                      @Valid @RequestBody CategoryProposalRequest request) {
        return proposalService.create(currentUser, request);
    }

    @GetMapping("/category-proposals/me")
    public List<CategoryProposalDto> getMine(@AuthenticationPrincipal User currentUser) {
        return proposalService.getMine(currentUser.getId());
    }

    @GetMapping("/admin/category-proposals")
    public List<CategoryProposalDto> getAll(@RequestParam(required = false) ProposalStatus status) {
        return proposalService.getAll(status);
    }
}
