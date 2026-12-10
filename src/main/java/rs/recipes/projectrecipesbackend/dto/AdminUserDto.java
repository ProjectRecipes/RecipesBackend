package rs.recipes.projectrecipesbackend.dto;

public class AdminUserDto {

    private Long id;
    private String username;
    private String email;
    private String role;
    private boolean enabled;

    public AdminUserDto(Long id, String username, String email, String role, boolean enabled) {
        this.id = id;
        this.username = username;
        this.email = email;
        this.role = role;
        this.enabled = enabled;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public String getRole() {
        return role;
    }

    public String getEmail() {
        return email;
    }

    public String getUsername() {
        return username;
    }

    public Long getId() {
        return id;
    }
}