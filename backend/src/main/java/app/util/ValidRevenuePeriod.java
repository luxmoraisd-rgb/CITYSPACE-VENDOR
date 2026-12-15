
package app.util;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import jakarta.validation.ReportAsSingleViolation;
import jakarta.validation.constraints.Pattern;


@Pattern(regexp = "(?i)6months|12months|maximum")
@Constraint(validatedBy = {})
@ReportAsSingleViolation
@Target({
    ElementType.FIELD,
    ElementType.PARAMETER,
    ElementType.ANNOTATION_TYPE
})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface ValidRevenuePeriod {

    String message() default
            "Period must be 6months, 12months or maximum";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}

