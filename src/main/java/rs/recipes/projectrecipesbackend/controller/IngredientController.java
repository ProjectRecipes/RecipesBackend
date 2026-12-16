package rs.recipes.projectrecipesbackend.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import rs.recipes.projectrecipesbackend.dto.IngredientDto;
import rs.recipes.projectrecipesbackend.service.PantryService;

import java.util.List;

/** Predefined ingredients (US-10). Example: /api/ingredients?name=mil */
@RestController
@RequestMapping("/api/ingredients")
@RequiredArgsConstructor
public class IngredientController {

    private final PantryService pantryService;

    @GetMapping
    public List<IngredientDto> getIngredients(@RequestParam(required = false) String name) {
        return pantryService.getIngredients(name);
    }
}