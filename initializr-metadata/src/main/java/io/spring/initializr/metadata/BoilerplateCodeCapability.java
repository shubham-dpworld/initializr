package io.spring.initializr.metadata;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class BoilerplateCodeCapability extends ServiceCapability<List<BoilerplateCode>> {

    private final List<BoilerplateCode> content = new ArrayList<>();

    public BoilerplateCodeCapability() {
        super("boilerplateCode", ServiceCapabilityType.HIERARCHICAL_MULTI_SELECT,
                "Boilerplate Code Options", "API integration boilerplate code options");
    }

    @Override
    public List<BoilerplateCode> getContent() {
        return Collections.unmodifiableList(this.content);
    }

    public BoilerplateCode get(String id) {
        return this.content.stream()
                .filter(it -> id.equals(it.getId()))
                .findFirst()
                .orElse(null);
    }

    @Override
    public void merge(List<BoilerplateCode> otherContent) {
        otherContent.forEach(it -> {
            if (get(it.getId()) == null) {
                this.content.add(it);
            }
        });
    }
}