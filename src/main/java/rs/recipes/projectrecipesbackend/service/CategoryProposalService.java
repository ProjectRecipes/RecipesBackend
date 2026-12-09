package rs.recipes.projectrecipesbackend.service;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import rs.recipes.projectrecipesbackend.domain.CategoryProposal;
import rs.recipes.projectrecipesbackend.domain.User;
import rs.recipes.projectrecipesbackend.domain.enums.ProposalStatus;
import rs.recipes.projectrecipesbackend.dto.CategoryProposalDto;
import rs.recipes.projectrecipesbackend.dto.CategoryProposalRequest;
import rs.recipes.projectrecipesbackend.repository.CategoryProposalRepository;
import rs.recipes.projectrecipesbackend.repository.IngredientCategoryRepository;

import java.util.List;

/** Users propose new ingredient categories, the administrator sees all proposals (US-3.3). */
@Service
@RequiredArgsConstructor
public class CategoryProposalService {

    private final CategoryProposalRepository proposalRepository;
    private final IngredientCategoryRepository categoryRepository;

    @Transactional
    public CategoryProposalDto create(User proposer, CategoryProposalRequest request) {
        String categoryName = request.proposedCategoryName().trim();

        if (categoryRepository.existsByNameIgnoreCase(categoryName)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Category \"" + categoryName + "\" already exists.");
        }
        if (proposalRepository.existsByProposerIdAndProposedCategoryNameIgnoreCaseAndStatus(
                proposer.getId(), categoryName, ProposalStatus.PENDING)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "You already proposed \"" + categoryName + "\" and it is waiting for review.");
        }

        CategoryProposal proposal = new CategoryProposal();
        proposal.setProposer(proposer);
        proposal.setItemName(request.itemName().trim());
        proposal.setProposedCategoryName(categoryName);
        proposal.setExplanation(blankToNull(request.explanation()));
        return toDto(proposalRepository.save(proposal));
    }

    @Transactional(readOnly = true)
    public List<CategoryProposalDto> getMine(Long proposerId) {
        return proposalRepository.findByProposerIdOrderByCreatedAtDesc(proposerId).stream()
                .map(this::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<CategoryProposalDto> getAll(ProposalStatus status) {
        List<CategoryProposal> proposals = status == null
                ? proposalRepository.findAllByOrderByCreatedAtDesc()
                : proposalRepository.findByStatusOrderByCreatedAtDesc(status);
        return proposals.stream().map(this::toDto).toList();
    }

    private CategoryProposalDto toDto(CategoryProposal p) {
        return new CategoryProposalDto(
                p.getId(),
                p.getProposer().getUsername(),
                p.getItemName(),
                p.getProposedCategoryName(),
                p.getExplanation(),
                p.getStatus(),
                p.getSuggestedCategory() != null ? p.getSuggestedCategory().getName() : null,
                p.getAdminResponse(),
                p.getCreatedAt(),
                p.getResolvedAt());
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
