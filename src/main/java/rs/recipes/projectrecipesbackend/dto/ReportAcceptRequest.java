package rs.recipes.projectrecipesbackend.dto;

/** The administrator accepts a report and can also remove the reported content (US-9.1). */
public record ReportAcceptRequest(boolean removeContent) {}
