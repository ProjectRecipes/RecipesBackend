package rs.recipes.projectrecipesbackend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import rs.recipes.projectrecipesbackend.domain.CategoryProposal;
import rs.recipes.projectrecipesbackend.domain.enums.ProposalStatus;

import java.util.List;

@Repository
public interface CategoryProposalRepository extends JpaRepository<CategoryProposal, Long> {

    List<CategoryProposal> findAllByOrderByCreatedAtDesc();

    List<CategoryProposal> findByStatusOrderByCreatedAtDesc(ProposalStatus status);

    List<CategoryProposal> findByProposerIdOrderByCreatedAtDesc(Long proposerId);

    boolean existsByProposerIdAndProposedCategoryNameIgnoreCaseAndStatus(Long proposerId, String proposedCategoryName,
                                                                         ProposalStatus status);
}
