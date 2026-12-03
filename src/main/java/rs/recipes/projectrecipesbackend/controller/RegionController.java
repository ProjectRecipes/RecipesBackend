package rs.recipes.projectrecipesbackend.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import rs.recipes.projectrecipesbackend.dto.RegionDto;
import rs.recipes.projectrecipesbackend.repository.RegionRepository;

import java.util.List;

@RestController
@RequestMapping("/api/regions")
@RequiredArgsConstructor
public class RegionController {

    private final RegionRepository regionRepository;

    @GetMapping
    public List<RegionDto> getRegions() {
        return regionRepository.findAllByOrderByCountryAscNameAsc().stream()
                .map(r -> new RegionDto(r.getId(), r.getName(), r.getCountry(), r.getLatitude(), r.getLongitude()))
                .toList();
    }
}