package rs.recipes.projectrecipesbackend.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = StepDurationValidator.class)
public @interface ValidStepDuration {

    String message() default "Duration is required for this preparation type.";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}