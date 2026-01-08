package com.ifco.taas.telemetry.infrastructure.out.persistence.jpa;

import com.ifco.taas.telemetry.infrastructure.out.persistence.entity.TelemetryEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TelemetryJpaRepository extends JpaRepository<TelemetryEntity, Long> {
}
