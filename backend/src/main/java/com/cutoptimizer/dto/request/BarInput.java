package com.cutoptimizer.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record BarInput(
        @NotNull @Positive Integer length,
        @NotNull @Positive Integer quantity
) {
}