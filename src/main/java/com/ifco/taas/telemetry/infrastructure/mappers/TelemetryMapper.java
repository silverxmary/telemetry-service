package com.ifco.taas.telemetry.infrastructure.mappers;

import com.ifco.taas.telemetry.domain.model.DeviceStatus;
import com.ifco.taas.telemetry.domain.model.RecordTelemetry;
import com.ifco.taas.telemetry.infrastructure.in.http.dto.DeviceStatusResponse;
import com.ifco.taas.telemetry.infrastructure.in.http.dto.RecordTelemetryDto;
import com.ifco.taas.telemetry.infrastructure.dto.TelemetryRecordedEvent;
import com.ifco.taas.telemetry.infrastructure.out.persistence.entity.TelemetryEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface TelemetryMapper {

    RecordTelemetry toDomain(RecordTelemetryDto dto);

    @Mapping(target = "id", ignore = true)
    @Mapping(source = "measurement", target = "temperature")
    @Mapping(source = "date", target = "recordedAt")
    @Mapping(target = "createdAt", ignore = true)
    TelemetryEntity toEntity(RecordTelemetry telemetry);

    @Mapping(source = "measurement", target = "temperature")
    @Mapping(source = "date", target = "occurredAt")
    TelemetryRecordedEvent toEvent(RecordTelemetry domain);

    @Mapping(target = "date", source = "occurredAt")
    @Mapping(target = "measurement", source = "temperature")
    RecordTelemetry toDomain(TelemetryRecordedEvent event);

    default DeviceStatusResponse toResponse(DeviceStatus domain) {
        if (domain == null) return null;
        return DeviceStatusResponse.builder()
                .deviceId(domain.deviceId())
                .lastTemperature(domain.lastTemperature())
                .lastUpdate(domain.lastUpdate())
                .build();
    }
}
