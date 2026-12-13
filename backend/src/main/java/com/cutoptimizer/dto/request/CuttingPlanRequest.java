package com.cutoptimizer.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.util.List;

public record CuttingPlanRequest(
        @NotEmpty List<@NotNull @Valid BarInput> bars,
        @NotEmpty List<@NotNull @Valid PieceInput> pieces,
        @NotNull @PositiveOrZero Integer kerf
) {
}
