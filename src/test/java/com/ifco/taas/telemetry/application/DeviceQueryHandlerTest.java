package com.ifco.taas.telemetry.application;

import com.ifco.taas.telemetry.domain.model.DeviceStatus;
import com.ifco.taas.telemetry.domain.ports.out.DeviceStatusRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DeviceQueryHandlerTest {

    @Mock
    private DeviceStatusRepository repository;

    @InjectMocks
    private DeviceQueryHandler queryHandler;

    @Test
    void handle_shouldReturnDeviceStatus_whenDeviceExists() {
        // Given a device ID and an existing device status
        Long deviceId = 1L;
        var expectedStatus = new DeviceStatus(deviceId, 20.0, LocalDateTime.now());
        when(repository.findById(deviceId)).thenReturn(Optional.of(expectedStatus));

        // When querying for the device status
        Optional<DeviceStatus> result = queryHandler.handle(deviceId);

        // Then it should return the expected device status
        assertThat(result).isPresent().contains(expectedStatus);
    }

    @Test
    void handle_shouldReturnEmpty_whenDeviceDoesNotExist() {
        // Given a device ID that does not exist
        Long deviceId = 99L;
        when(repository.findById(deviceId)).thenReturn(Optional.empty());

        // When querying for the device status
        Optional<DeviceStatus> result = queryHandler.handle(deviceId);

        // Then it should return an empty optional
        assertThat(result).isEmpty();
    }
}
