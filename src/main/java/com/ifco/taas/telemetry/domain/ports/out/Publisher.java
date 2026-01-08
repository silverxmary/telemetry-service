package com.ifco.taas.telemetry.domain.ports.out;

import com.ifco.taas.telemetry.domain.model.RecordTelemetry;

public interface Publisher {
    void publish(RecordTelemetry telemetry);
}