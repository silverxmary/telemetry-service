package com.ifco.taas.telemetry.application;

import com.ifco.taas.telemetry.domain.model.RecordTelemetry;
import com.ifco.taas.telemetry.domain.ports.out.Publisher;
import com.ifco.taas.telemetry.domain.ports.out.TelemetryRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;

import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class RecordTelemetryCommandHandlerTest {

    @Mock
    private TelemetryRepository telemetryRepository;

    @Mock
    private Publisher publisher;

    @InjectMocks
    private RecordTelemetryCommandHandler commandHandler;

    @Test
    void handle_shouldSaveTelemetryAndPublishEvent() {
        // Given a record telemetry command
        var command = new RecordTelemetry(1L, 25.5, LocalDateTime.now());

        // When the handler processes the command
        commandHandler.handle(command);

        // Then it should save the telemetry to the repository
        verify(telemetryRepository).save(command);

        // And it should publish a telemetry recorded event
        verify(publisher).publish(command);
    }
}
