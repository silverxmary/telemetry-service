package com.ifco.taas.telemetry.infrastructure.in.http.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

import java.time.LocalDateTime;

@Builder
public record DeviceStatusResponse(
        @Schema(description = "Unique identifier of the device", example = "202")
        Long deviceId,

        @Schema(description = "Last recorded measurement (temperature)", example = "22.5")
        Double lastTemperature,

        @Schema(description = "Timestamp of the last update", example = "2025-01-31T10:00:00")
        LocalDateTime lastUpdate
) {}