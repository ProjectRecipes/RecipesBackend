package rs.recipes.projectrecipesbackend.dto;

import java.util.List;

/** One page of results: the items plus what the frontend needs for the paginator. */
public record PageDto<T>(
        List<T> content,
        int page,
        int size,
        long totalElements,
        int totalPages) {}