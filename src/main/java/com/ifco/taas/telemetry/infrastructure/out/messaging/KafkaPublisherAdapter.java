package com.ifco.taas.telemetry.infrastructure.out.messaging;

import com.ifco.taas.telemetry.domain.model.RecordTelemetry;
import com.ifco.taas.telemetry.domain.ports.out.Publisher;
import com.ifco.taas.telemetry.infrastructure.mappers.TelemetryMapper;
import com.ifco.taas.telemetry.infrastructure.dto.TelemetryRecordedEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class KafkaPublisherAdapter implements Publisher {

    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final TelemetryMapper telemetryMapper;
    private static final String TOPIC = "telemetry-recorded";

    @Override
    public void publish(RecordTelemetry telemetry) {
        TelemetryRecordedEvent msg = telemetryMapper.toEvent(telemetry);

        kafkaTemplate.send(TOPIC, String.valueOf(msg.deviceId()), msg);
    }
}