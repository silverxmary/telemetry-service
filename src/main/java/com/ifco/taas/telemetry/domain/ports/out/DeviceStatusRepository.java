package com.ifco.taas.telemetry.domain.ports.out;

import com.ifco.taas.telemetry.domain.model.DeviceStatus;

import java.util.Optional;

public interface DeviceStatusRepository {
    Optional<DeviceStatus> findById(Long deviceId);
    void save(DeviceStatus status);
    //List<DeviceStatus> findAll(int offset, int limit);
    }