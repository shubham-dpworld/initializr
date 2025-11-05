package io.spring.initializr.generator.condition;

import io.spring.initializr.generator.project.MutableProjectDescription;
import io.spring.initializr.generator.project.ProjectDescription;

import org.springframework.context.annotation.ConditionContext;
import org.springframework.core.type.AnnotatedTypeMetadata;

class OnBoilerplateCodeCondition extends ProjectGenerationCondition {

    @Override
    protected boolean matches(ProjectDescription description, ConditionContext context,
                              AnnotatedTypeMetadata metadata) {
        String id = (String) metadata
                .getAnnotationAttributes(ConditionalOnBoilerplateCode.class.getName())
                .get("value");

        // Check if boilerplate code is requested
        // This requires extending ProjectDescription to include boilerplate codes
        return description instanceof MutableProjectDescription mutableDescription
                && mutableDescription.getRequestedBoilerplateCodes().contains(id);
    }
}