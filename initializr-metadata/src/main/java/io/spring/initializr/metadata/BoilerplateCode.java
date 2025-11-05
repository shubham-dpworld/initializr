package io.spring.initializr.metadata;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public class BoilerplateCode extends MetadataElement {

    private String type;
    private String description;

    public BoilerplateCode() {
    }

    public BoilerplateCode(String id, String name, String type) {
        super(id, name);
        this.type = type;
    }

    public String getType() {
        return this.type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getDescription() {
        return this.description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public static BoilerplateCode create(String id, String name, String type) {
        return new BoilerplateCode(id, name, type);
    }
}