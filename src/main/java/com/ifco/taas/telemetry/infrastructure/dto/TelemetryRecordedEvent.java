package com.ifco.taas.telemetry.infrastructure.dto;

import java.time.LocalDateTime;

public record TelemetryRecordedEvent(
        Long deviceId,
        Double temperature,
        LocalDateTime occurredAt
) {}
