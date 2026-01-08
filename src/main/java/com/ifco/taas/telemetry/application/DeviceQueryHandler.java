package com.ifco.taas.telemetry.application;

import com.ifco.taas.telemetry.domain.model.DeviceStatus;
import com.ifco.taas.telemetry.domain.ports.out.DeviceStatusRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class DeviceQueryHandler {
    private final DeviceStatusRepository repository;

    public Optional<DeviceStatus> handle(Long deviceStatusIdQuery) {
        return repository.findById(deviceStatusIdQuery);
    }
}