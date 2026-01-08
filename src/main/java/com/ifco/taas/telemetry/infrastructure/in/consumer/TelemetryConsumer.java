package com.ifco.taas.telemetry.infrastructure.in.consumer;

import com.ifco.taas.telemetry.application.EventHandler;
import com.ifco.taas.telemetry.infrastructure.dto.TelemetryRecordedEvent;
import com.ifco.taas.telemetry.infrastructure.mappers.TelemetryMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class TelemetryConsumer {
    private final EventHandler handler;
    private final TelemetryMapper telemetryMapper;

    @KafkaListener(topics = "telemetry-recorded", groupId = "projection-group")
    public void onTelemetryRecorded(TelemetryRecordedEvent event) {
        handler.process(telemetryMapper.toDomain(event));
    }
}