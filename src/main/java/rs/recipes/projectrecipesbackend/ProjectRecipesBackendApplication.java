package rs.recipes.projectrecipesbackend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
public class ProjectRecipesBackendApplication {

    public static void main(String[] args) {
        SpringApplication.run(ProjectRecipesBackendApplication.class, args);
    }

}
