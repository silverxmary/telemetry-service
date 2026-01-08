package com.ifco.taas.telemetry.infrastructure.in.http.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public record RecordTelemetryDto(
        @NotNull @Schema(example = "1") Long deviceId,
        @NotNull @Schema(example = "25.5") Double measurement,
        @NotNull @Schema(example = "2025-01-31T13:00:00") LocalDateTime date
) {}