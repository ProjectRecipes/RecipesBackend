package rs.recipes.projectrecipesbackend.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import rs.recipes.projectrecipesbackend.domain.lookup.LookupType;
import rs.recipes.projectrecipesbackend.dto.LookupDto;
import rs.recipes.projectrecipesbackend.dto.LookupRequest;
import rs.recipes.projectrecipesbackend.service.LookupService;

import java.util.List;

/**
 * US-3.2: recipe types, ingredient categories and allergens.
 * Reading is available to logged-in users; changes only to administrators
 * (/api/admin/** is restricted to ADMIN in WebSecurityConfig).
 */
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class LookupController {

    private final LookupService lookupService;

    @GetMapping("/lookups/{type}")
    public List<LookupDto> getAll(@PathVariable String type) {
        return lookupService.getAll(LookupType.fromPath(type));
    }

    @PostMapping("/admin/lookups/{type}")
    @ResponseStatus(HttpStatus.CREATED)
    public LookupDto create(@PathVariable String type, @Valid @RequestBody LookupRequest request) {
        return lookupService.create(LookupType.fromPath(type), request);
    }

    @PutMapping("/admin/lookups/{type}/{id}")
    public LookupDto update(@PathVariable String type, @PathVariable Long id,
                            @Valid @RequestBody LookupRequest request) {
        return lookupService.update(LookupType.fromPath(type), id, request);
    }

    @DeleteMapping("/admin/lookups/{type}/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable String type, @PathVariable Long id) {
        lookupService.delete(LookupType.fromPath(type), id);
    }
}
