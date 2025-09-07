package com.example.project_backend.dto;

import jakarta.validation.constraints.NotNull;

public class BooleanUpdateRequest {

    @NotNull(message = "Value is required")
    private Boolean value;

    public Boolean getValue() {
        return value;
    }

    public void setValue(Boolean value) {
        this.value = value;
    }
}
