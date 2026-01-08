package com.ifco.taas.telemetry.infrastructure.out.redis;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ifco.taas.telemetry.domain.model.DeviceStatus;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.HashOperations;
import org.springframework.data.redis.core.RedisTemplate;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RedisDeviceStatusRepositoryAdapterTest {

    @Mock
    private RedisTemplate<String, String> redisTemplate;

    @Mock
    private HashOperations<String, Object, Object> hashOperations;

    @Mock
    private ObjectMapper objectMapper;

    @InjectMocks
    private RedisDeviceStatusRepositoryAdapter adapter;

    @Test
    void findById_shouldReturnDeviceStatus_whenExists() throws JsonProcessingException {
        // Given
        Long deviceId = 1L;
        String json = "{\"deviceId\":1,\"lastTemperature\":25.5}";
        var expectedStatus = new DeviceStatus(deviceId, 25.5, LocalDateTime.now());

        when(redisTemplate.opsForHash()).thenReturn(hashOperations);
        when(hashOperations.get("device_status", deviceId.toString())).thenReturn(json);
        when(objectMapper.readValue(json, DeviceStatus.class)).thenReturn(expectedStatus);

        // When
        Optional<DeviceStatus> result = adapter.findById(deviceId);

        // Then
        assertThat(result).isPresent().contains(expectedStatus);
    }

    @Test
    void findById_shouldReturnEmpty_whenDoesNotExist() {
        // Given
        Long deviceId = 1L;
        when(redisTemplate.opsForHash()).thenReturn(hashOperations);
        when(hashOperations.get("device_status", deviceId.toString())).thenReturn(null);

        // When
        Optional<DeviceStatus> result = adapter.findById(deviceId);

        // Then
        assertThat(result).isEmpty();
    }

    @Test
    void save_shouldSaveDeviceStatus() throws JsonProcessingException {
        // Given
        var status = new DeviceStatus(1L, 25.5, LocalDateTime.now());
        String json = "{\"deviceId\":1,\"lastTemperature\":25.5}";

        when(objectMapper.writeValueAsString(status)).thenReturn(json);
        when(redisTemplate.opsForHash()).thenReturn(hashOperations);

        // When
        adapter.save(status);

        // Then
        verify(hashOperations).put("device_status", status.deviceId().toString(), json);
    }
}
