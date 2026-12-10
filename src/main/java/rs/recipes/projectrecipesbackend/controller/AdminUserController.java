package rs.recipes.projectrecipesbackend.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import rs.recipes.projectrecipesbackend.dto.AdminUserDto;
import rs.recipes.projectrecipesbackend.service.UserService;

import java.util.List;

@RestController
@RequestMapping(value = "/api/admin/users", produces = MediaType.APPLICATION_JSON_VALUE)
public class AdminUserController {

    @Autowired
    private UserService userService;

    @GetMapping
    public ResponseEntity<List<AdminUserDto>> getAllUsers() {
        return ResponseEntity.ok(userService.getAllUsers());
    }

    @PutMapping("/{id}/admin-role")
    public ResponseEntity<AdminUserDto> grantAdminRole(@PathVariable Long id) {
        return ResponseEntity.ok(userService.grantAdminRole(id));
    }

}