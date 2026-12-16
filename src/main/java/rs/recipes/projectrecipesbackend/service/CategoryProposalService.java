package rs.recipes.projectrecipesbackend.service;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import rs.recipes.projectrecipesbackend.domain.CategoryProposal;
import rs.recipes.projectrecipesbackend.domain.User;
import rs.recipes.projectrecipesbackend.domain.enums.NotificationTargetType;
import rs.recipes.projectrecipesbackend.domain.enums.NotificationType;
import rs.recipes.projectrecipesbackend.domain.enums.ProposalStatus;
import rs.recipes.projectrecipesbackend.domain.lookup.IngredientCategory;
import rs.recipes.projectrecipesbackend.dto.CategoryProposalDecisionRequest;
import rs.recipes.projectrecipesbackend.dto.CategoryProposalDto;
import rs.recipes.projectrecipesbackend.dto.CategoryProposalRequest;
import rs.recipes.projectrecipesbackend.repository.CategoryProposalRepository;
import rs.recipes.projectrecipesbackend.repository.IngredientCategoryRepository;

import java.time.LocalDateTime;
import java.util.List;

/** Users propose new ingredient categories, the administrator reviews them (US-3.3). */
@Service
@RequiredArgsConstructor
public class CategoryProposalService {

    private final CategoryProposalRepository proposalRepository;
    private final IngredientCategoryRepository categoryRepository;
    private final NotificationService notificationService;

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
        CategoryProposal saved = proposalRepository.save(proposal);

        notificationService.notifyAdmins(NotificationType.CATEGORY_PROPOSAL_CREATED,
                proposer.getUsername() + " proposed a new category \"" + categoryName + "\" for " + saved.getItemName() + ".",
                NotificationTargetType.CATEGORY_PROPOSAL, saved.getId());
        return toDto(saved);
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

    /** Accepts the proposal and creates the proposed ingredient category. */
    @Transactional
    public CategoryProposalDto accept(Long id, CategoryProposalDecisionRequest decision) {
        CategoryProposal proposal = findPendingOrThrow(id);
        String categoryName = proposal.getProposedCategoryName();

        if (categoryRepository.existsByNameIgnoreCase(categoryName)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Category \"" + categoryName + "\" already exists. Suggest it as an alternative instead.");
        }

        IngredientCategory category = new IngredientCategory();
        category.setName(categoryName);
        proposal.setSuggestedCategory(categoryRepository.save(category));
        return resolve(proposal, ProposalStatus.ACCEPTED, decision);
    }

    /** Rejects the proposal, optionally with an explanation for the user. */
    @Transactional
    public CategoryProposalDto reject(Long id, CategoryProposalDecisionRequest decision) {
        return resolve(findPendingOrThrow(id), ProposalStatus.REJECTED, decision);
    }

    /** Suggests an existing ingredient category instead of creating a new one. */
    @Transactional
    public CategoryProposalDto suggestAlternative(Long id, CategoryProposalDecisionRequest decision) {
        CategoryProposal proposal = findPendingOrThrow(id);
        if (decision == null || decision.categoryId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Choose an existing category to suggest.");
        }
        IngredientCategory category = categoryRepository.findById(decision.categoryId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Category not found."));

        proposal.setSuggestedCategory(category);
        return resolve(proposal, ProposalStatus.ALTERNATIVE_SUGGESTED, decision);
    }

    private CategoryProposalDto resolve(CategoryProposal proposal, ProposalStatus status,
                                        CategoryProposalDecisionRequest decision) {
        proposal.setStatus(status);
        proposal.setAdminResponse(decision != null ? blankToNull(decision.adminResponse()) : null);
        proposal.setResolvedAt(LocalDateTime.now());
        CategoryProposal saved = proposalRepository.save(proposal);

        notificationService.notify(saved.getProposer(), NotificationType.CATEGORY_PROPOSAL_RESOLVED,
                decisionMessage(saved), NotificationTargetType.CATEGORY_PROPOSAL, saved.getId());
        return toDto(saved);
    }

    private String decisionMessage(CategoryProposal p) {
        String name = "\"" + p.getProposedCategoryName() + "\"";
        return switch (p.getStatus()) {
            case ACCEPTED -> "Your request for the category " + name + " was accepted.";
            case REJECTED -> "Your request for the category " + name + " was rejected.";
            case ALTERNATIVE_SUGGESTED -> "For your request " + name + " the administrator suggested the existing category \""
                    + p.getSuggestedCategory().getName() + "\".";
            case PENDING -> "Your request for the category " + name + " is waiting for review.";
        };
    }

    private CategoryProposal findPendingOrThrow(Long id) {
        CategoryProposal proposal = proposalRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Request not found."));
        if (proposal.getStatus() != ProposalStatus.PENDING) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "This request has already been processed.");
        }
        return proposal;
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
