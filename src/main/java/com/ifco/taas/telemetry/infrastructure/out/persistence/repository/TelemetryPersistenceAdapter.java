package com.ifco.taas.telemetry.infrastructure.out.persistence.repository;

import com.ifco.taas.telemetry.domain.model.RecordTelemetry;
import com.ifco.taas.telemetry.domain.ports.out.TelemetryRepository;
import com.ifco.taas.telemetry.infrastructure.mappers.TelemetryMapper;
import com.ifco.taas.telemetry.infrastructure.out.persistence.entity.TelemetryEntity;
import com.ifco.taas.telemetry.infrastructure.out.persistence.jpa.TelemetryJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class TelemetryPersistenceAdapter implements TelemetryRepository {

    private final TelemetryJpaRepository telemetryJpaRepository;
    private final TelemetryMapper telemetryMapper;

    @Override
    public void save(RecordTelemetry telemetry) {

        telemetryJpaRepository.save(telemetryMapper.toEntity(telemetry));
    }
}