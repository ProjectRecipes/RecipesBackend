package rs.recipes.projectrecipesbackend.dto;

/** A report together with a preview of the reported content (US-9.1). */
public record ReportDetailsDto(
        ReportDto report,
        ReportedContentDto content) {}
