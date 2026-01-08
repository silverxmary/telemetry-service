package com.ifco.taas.telemetry.infrastructure.out.redis;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ifco.taas.telemetry.domain.model.DeviceStatus;
import com.ifco.taas.telemetry.domain.ports.out.DeviceStatusRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class RedisDeviceStatusRepositoryAdapter implements DeviceStatusRepository {

    private final RedisTemplate<String, String> redisTemplate; // Cambiado a String
    private final ObjectMapper objectMapper;
    private static final String HASH_KEY = "device_status";

    @Override
    public Optional<DeviceStatus> findById(Long deviceId) {
        Object data = redisTemplate.opsForHash().get(HASH_KEY, deviceId.toString());
        if (data == null) return Optional.empty();
        try {
            // Convertimos el String JSON manualmente al Objeto de Dominio
            return Optional.of(objectMapper.readValue(data.toString(), DeviceStatus.class));
        } catch (Exception e) {
            return Optional.empty();
        }
    }

    @Override
    public void save(DeviceStatus status) {
        try {
            // Convertimos el Objeto a String JSON manualmente
            String json = objectMapper.writeValueAsString(status);
            redisTemplate.opsForHash().put(HASH_KEY, status.deviceId().toString(), json);
        } catch (Exception e) {
            throw new RuntimeException("Error serializing DeviceStatus", e);
        }
    }
}