package com.ifco.taas.telemetry.infrastructure.mappers;

import com.ifco.taas.telemetry.domain.model.DeviceStatus;
import com.ifco.taas.telemetry.domain.model.RecordTelemetry;
import com.ifco.taas.telemetry.infrastructure.dto.TelemetryRecordedEvent;
import com.ifco.taas.telemetry.infrastructure.in.http.dto.DeviceStatusResponse;
import com.ifco.taas.telemetry.infrastructure.in.http.dto.RecordTelemetryDto;
import com.ifco.taas.telemetry.infrastructure.out.persistence.entity.TelemetryEntity;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

class TelemetryMapperTest {

    private final TelemetryMapper mapper = Mappers.getMapper(TelemetryMapper.class);

    @Test
    void toDomain_shouldMapDtoToDomain() {
        // Given
        var dto = new RecordTelemetryDto(1L, 25.5, LocalDateTime.now());

        // When
        RecordTelemetry result = mapper.toDomain(dto);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.deviceId()).isEqualTo(dto.deviceId());
        assertThat(result.measurement()).isEqualTo(dto.measurement());
        assertThat(result.date()).isEqualTo(dto.date());
    }

    @Test
    void toEntity_shouldMapDomainToEntity() {
        // Given
        var domain = new RecordTelemetry(1L, 25.5, LocalDateTime.now());

        // When
        TelemetryEntity result = mapper.toEntity(domain);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getDeviceId()).isEqualTo(domain.deviceId());
        assertThat(result.getTemperature()).isEqualTo(domain.measurement());
        assertThat(result.getRecordedAt()).isEqualTo(domain.date());
    }

    @Test
    void toEvent_shouldMapDomainToEvent() {
        // Given
        var domain = new RecordTelemetry(1L, 25.5, LocalDateTime.now());

        // When
        TelemetryRecordedEvent result = mapper.toEvent(domain);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.deviceId()).isEqualTo(domain.deviceId());
        assertThat(result.temperature()).isEqualTo(domain.measurement());
        assertThat(result.occurredAt()).isEqualTo(domain.date());
    }

    @Test
    void toDomain_shouldMapEventToDomain() {
        // Given
        var event = new TelemetryRecordedEvent(1L, 25.5, LocalDateTime.now());

        // When
        RecordTelemetry result = mapper.toDomain(event);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.deviceId()).isEqualTo(event.deviceId());
        assertThat(result.measurement()).isEqualTo(event.temperature());
        assertThat(result.date()).isEqualTo(event.occurredAt());
    }

    @Test
    void toResponse_shouldMapDomainToResponse() {
        // Given
        var domain = new DeviceStatus(1L, 25.5, LocalDateTime.now());

        // When
        DeviceStatusResponse result = mapper.toResponse(domain);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.deviceId()).isEqualTo(domain.deviceId());
        assertThat(result.lastTemperature()).isEqualTo(domain.lastTemperature());
        assertThat(result.lastUpdate()).isEqualTo(domain.lastUpdate());
    }
}
