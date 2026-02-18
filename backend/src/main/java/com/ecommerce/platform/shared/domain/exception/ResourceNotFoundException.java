package com.ecommerce.platform.shared.domain.exception;

public class ResourceNotFoundException extends DomainException {

    private final String resourceName;
    private final String identifier;

    public ResourceNotFoundException(String resourceName, String identifier) {
        super("Resource '%s' with identifier '%s' was not found".formatted(resourceName, identifier));
        this.resourceName = resourceName;
        this.identifier = identifier;
    }

    public String getResourceName() {
        return resourceName;
    }

    public String getIdentifier() {
        return identifier;
    }
}
