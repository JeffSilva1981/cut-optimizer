package com.cutoptimizer.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record PieceInput(
        @NotNull @Positive Integer length,
        @NotNull @Positive Integer quantity,
        @NotBlank String label
) {
}
