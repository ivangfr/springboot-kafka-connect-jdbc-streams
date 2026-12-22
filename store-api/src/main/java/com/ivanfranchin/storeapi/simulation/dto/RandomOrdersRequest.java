package com.ivanfranchin.storeapi.simulation.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

public record RandomOrdersRequest(
        @Schema(example = "10") @Positive Integer total,
        @Schema(example = "100") @PositiveOrZero Integer sleep) {
}
