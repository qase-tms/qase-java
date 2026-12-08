package io.qase.commons.annotation;

import java.lang.annotation.*;

@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface Step {
    String value();

    /**
     * Expected result of the step. Supports the same {parameter} placeholders as the title.
     */
    String expectedResult() default "";

    /**
     * Input data of the step. Supports the same {parameter} placeholders as the title.
     */
    String data() default "";
}
