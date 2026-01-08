package com.ifco.taas.telemetry.domain.model;

import java.time.LocalDateTime;

public record DeviceStatus(
        Long deviceId,
        Double lastTemperature,
        LocalDateTime lastUpdate
) {

    public boolean isNewerThan(LocalDateTime otherDate) {
        return otherDate.isAfter(this.lastUpdate);
    }
}
