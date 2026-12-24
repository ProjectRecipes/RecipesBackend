package rs.recipes.projectrecipesbackend.config;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Copies the photos of the seed recipes from resources/seed-images/recipes into {upload-dir}/seed/recipes,
 * so that the paths saved in data.sql (/uploads/seed/recipes/...) work on every computer.
 * Files that already exist are not overwritten.
 */
@Component
public class SeedImageInitializer implements ApplicationRunner {

    private static final String SOURCE_PATTERN = "classpath:seed-images/recipes/*";
    private static final String TARGET_FOLDER = "seed/recipes";

    private final Log logger = LogFactory.getLog(getClass());

    @Value("${app.upload-dir}")
    private String uploadDir;

    @Override
    public void run(ApplicationArguments args) throws IOException {
        Path target = Paths.get(uploadDir, TARGET_FOLDER).toAbsolutePath();
        Files.createDirectories(target);

        Resource[] images = new PathMatchingResourcePatternResolver().getResources(SOURCE_PATTERN);
        for (Resource image : images) {
            String fileName = image.getFilename();
            if (fileName == null || !image.isReadable()) {
                continue;
            }
            Path file = target.resolve(fileName);
            if (Files.notExists(file)) {
                try (InputStream in = image.getInputStream()) {
                    Files.copy(in, file);
                }
            }
        }
        logger.info("Seed recipe photos ready in " + target + " (" + images.length + " files)");
    }
}
