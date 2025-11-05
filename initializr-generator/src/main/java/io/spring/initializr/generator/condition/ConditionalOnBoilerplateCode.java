package io.spring.initializr.generator.condition;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import org.springframework.context.annotation.Conditional;

@Retention(RetentionPolicy.RUNTIME)
@Target({ ElementType.TYPE, ElementType.METHOD })
@Documented
@Conditional(OnBoilerplateCodeCondition.class)
public @interface ConditionalOnBoilerplateCode {

    /**
     * The boilerplate code identifier.
     * @return the boilerplate code ID
     */
    String value();
}