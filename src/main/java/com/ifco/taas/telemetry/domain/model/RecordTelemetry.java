package com.ifco.taas.telemetry.domain.model;

import jakarta.validation.constraints.NotNull;
import lombok.Builder;

import java.time.LocalDateTime;

@Builder
public record RecordTelemetry(
        @NotNull
        Long deviceId,
        @NotNull
        Double measurement,
        @NotNull
        LocalDateTime date
){}
