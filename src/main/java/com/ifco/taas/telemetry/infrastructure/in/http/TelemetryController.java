package com.ifco.taas.telemetry.infrastructure.in.http;

import com.ifco.taas.telemetry.application.DeviceQueryHandler;
import com.ifco.taas.telemetry.application.RecordTelemetryCommandHandler;
import com.ifco.taas.telemetry.infrastructure.in.http.dto.DeviceStatusResponse;
import com.ifco.taas.telemetry.infrastructure.in.http.dto.RecordTelemetryDto;
import com.ifco.taas.telemetry.infrastructure.mappers.TelemetryMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/telemetry")
@Tag(name = "Telemetry", description = "Telemetry reception")
@RequiredArgsConstructor
public class TelemetryController {

    private final RecordTelemetryCommandHandler recordTelemetryCommandHandler;
    private final DeviceQueryHandler deviceQueryHandler;
    private final TelemetryMapper telemetryMapper;

    @Operation(summary = "Record telemetry", description = "Receives information from a device, persist and generates an event")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "202", description = "Accepted"),
            @ApiResponse(responseCode = "400", description = "Invalid")
    })
    @PostMapping
    public ResponseEntity<Void> record(@Valid @RequestBody RecordTelemetryDto request) {
        recordTelemetryCommandHandler.handle(telemetryMapper.toDomain(request));
        return ResponseEntity.accepted().build();
    }

    @Operation(summary = "Get latest device status", description = "Retrieves the most recent telemetry data for a specific device from the projection store (Redis)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Success"),
            @ApiResponse(responseCode = "404", description = "Device status not found")
    })

    @GetMapping("/devices/{deviceId}/status")
    public ResponseEntity<DeviceStatusResponse> getLatestStatus(@PathVariable Long deviceId) {
        return deviceQueryHandler.handle(deviceId)
                .map(telemetryMapper::toResponse)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

}