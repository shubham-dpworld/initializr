
package io.spring.initializr.apigen.model;

public enum AuthType {

	NONE, BEARER_TOKEN, API_KEY, BASIC_AUTH, CUSTOM_HEADER;

    public boolean isTokenBased() {
        return this == BEARER_TOKEN || this == API_KEY;
    }

}