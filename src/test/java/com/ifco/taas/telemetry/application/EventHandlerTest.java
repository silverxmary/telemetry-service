package com.ifco.taas.telemetry.application;

import com.ifco.taas.telemetry.domain.model.DeviceStatus;
import com.ifco.taas.telemetry.domain.model.RecordTelemetry;
import com.ifco.taas.telemetry.domain.ports.out.DeviceStatusRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EventHandlerTest {

    @Mock
    private DeviceStatusRepository deviceStatusRepository;

    @InjectMocks
    private EventHandler eventHandler;

    @Test
    void process_shouldSaveStatus_whenNoPreviousStatusExists() {
        // Given a telemetry record and no existing status for the device
        var command = new RecordTelemetry(1L, 25.0, LocalDateTime.now());
        when(deviceStatusRepository.findById(command.deviceId())).thenReturn(Optional.empty());

        // When processing the event
        eventHandler.process(command);

        // Then it should save the new status
        ArgumentCaptor<DeviceStatus> captor = ArgumentCaptor.forClass(DeviceStatus.class);
        verify(deviceStatusRepository).save(captor.capture());
        
        DeviceStatus savedStatus = captor.getValue();
        assertThat(savedStatus.deviceId()).isEqualTo(command.deviceId());
        assertThat(savedStatus.lastTemperature()).isEqualTo(command.measurement());
        assertThat(savedStatus.lastUpdate()).isEqualTo(command.date());
    }

    @Test
    void process_shouldUpdateStatus_whenNewerTelemetryReceived() {
        // Given an existing status and a newer telemetry record
        var oldDate = LocalDateTime.now().minusHours(1);
        var newDate = LocalDateTime.now();
        var existingStatus = new DeviceStatus(1L, 20.0, oldDate);
        var command = new RecordTelemetry(1L, 25.0, newDate);

        when(deviceStatusRepository.findById(command.deviceId())).thenReturn(Optional.of(existingStatus));

        // When processing the event
        eventHandler.process(command);

        // Then it should update the status with the new telemetry
        ArgumentCaptor<DeviceStatus> captor = ArgumentCaptor.forClass(DeviceStatus.class);
        verify(deviceStatusRepository).save(captor.capture());

        DeviceStatus savedStatus = captor.getValue();
        assertThat(savedStatus.deviceId()).isEqualTo(command.deviceId());
        assertThat(savedStatus.lastTemperature()).isEqualTo(command.measurement());
        assertThat(savedStatus.lastUpdate()).isEqualTo(command.date());
    }

    @Test
    void process_shouldNotUpdateStatus_whenOlderTelemetryReceived() {
        // Given an existing status and an older telemetry record
        var newerDate = LocalDateTime.now();
        var olderDate = LocalDateTime.now().minusHours(1);
        var existingStatus = new DeviceStatus(1L, 25.0, newerDate);
        var command = new RecordTelemetry(1L, 20.0, olderDate);

        when(deviceStatusRepository.findById(command.deviceId())).thenReturn(Optional.of(existingStatus));

        // When processing the event
        eventHandler.process(command);

        // Then it should not save any new status
        verify(deviceStatusRepository, never()).save(any());
    }
}
