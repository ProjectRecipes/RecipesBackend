package rs.recipes.projectrecipesbackend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import rs.recipes.projectrecipesbackend.domain.Report;
import rs.recipes.projectrecipesbackend.domain.enums.ReportStatus;
import rs.recipes.projectrecipesbackend.domain.enums.ReportTargetType;

import java.util.List;
import java.util.Optional;

@Repository
public interface ReportRepository extends JpaRepository<Report, Long> {

    List<Report> findByReporterIdOrderByCreatedAtDesc(Long reporterId);

    /** Finds the report only if it was sent by the given user. */
    Optional<Report> findByIdAndReporterId(Long id, Long reporterId);

    boolean existsByReporterIdAndTargetTypeAndTargetIdAndStatus(
            Long reporterId, ReportTargetType targetType, Long targetId, ReportStatus status);

    List<Report> findAllByOrderByCreatedAtDesc();

    List<Report> findByStatusInOrderByCreatedAtDesc(List<ReportStatus> statuses);

    /** Other reports of the same content that are still waiting for review. */
    List<Report> findByTargetTypeAndTargetIdAndStatus(ReportTargetType targetType, Long targetId, ReportStatus status);
}
