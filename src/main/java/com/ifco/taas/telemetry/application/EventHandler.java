package com.ifco.taas.telemetry.application;

import com.ifco.taas.telemetry.domain.model.DeviceStatus;
import com.ifco.taas.telemetry.domain.model.RecordTelemetry;
import com.ifco.taas.telemetry.domain.ports.out.DeviceStatusRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;


@Service
@RequiredArgsConstructor
public class EventHandler {
    private final DeviceStatusRepository deviceStatusRepository;

    public void process(RecordTelemetry command) {
        deviceStatusRepository.findById(command.deviceId())
                .ifPresentOrElse(
                        current -> {
                            if (current.isNewerThan(command.date())) {
                                saveStatus(command);
                            }
                        },
                        () -> saveStatus(command)
                );
    }

    private void saveStatus(RecordTelemetry command) {
        deviceStatusRepository.save(new DeviceStatus(
                command.deviceId(),
                command.measurement(),
                command.date()
        ));
    }
}