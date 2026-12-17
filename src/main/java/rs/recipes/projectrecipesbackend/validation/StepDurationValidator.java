package rs.recipes.projectrecipesbackend.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import rs.recipes.projectrecipesbackend.domain.enums.PreparationType;
import rs.recipes.projectrecipesbackend.dto.RecipeStepRequest;

import java.util.Set;

public class StepDurationValidator implements ConstraintValidator<ValidStepDuration, RecipeStepRequest> {

    private static final Set<PreparationType> DURATION_OPTIONAL = Set.of(PreparationType.NO_COOKING, PreparationType.OTHER);

    @Override
    public boolean isValid(RecipeStepRequest step, ConstraintValidatorContext context) {
        if (step == null || step.getPreparationType() == null) {
            return true;
        }
        if (DURATION_OPTIONAL.contains(step.getPreparationType()) || step.getDurationMinutes() != null) {
            return true;
        }

        context.disableDefaultConstraintViolation();
        context.buildConstraintViolationWithTemplate(context.getDefaultConstraintMessageTemplate())
                .addPropertyNode("durationMinutes")
                .addConstraintViolation();
        return false;
    }
}