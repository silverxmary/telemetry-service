package com.ifco.taas.telemetry.application;

import com.ifco.taas.telemetry.domain.model.RecordTelemetry;
import com.ifco.taas.telemetry.domain.ports.out.Publisher;
import com.ifco.taas.telemetry.domain.ports.out.TelemetryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class RecordTelemetryCommandHandler {

    private final TelemetryRepository telemetryRepository;
    private final Publisher publisher;

    @Transactional
    public void handle(RecordTelemetry input) {
        telemetryRepository.save(input);

        publisher.publish(input);
        
    }
}
