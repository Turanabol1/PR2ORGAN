package com.organdonor.business.validation;

import java.util.Collections;
import java.util.List;

public class ValidationException extends RuntimeException {

    private final List<String> errors;

    public ValidationException(List<String> errors) {
        super(String.join("; ", errors));
        this.errors = Collections.unmodifiableList(errors);
    }

    public ValidationException(String message) {
        super(message);
        this.errors = List.of(message);
    }

    
    public List<String> getErrors() { return errors; }
}
