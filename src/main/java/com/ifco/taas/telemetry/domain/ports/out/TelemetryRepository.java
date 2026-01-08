package com.ifco.taas.telemetry.domain.ports.out;

import com.ifco.taas.telemetry.domain.model.RecordTelemetry;

public interface TelemetryRepository {
    void save(RecordTelemetry telemetry);
}
