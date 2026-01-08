package com.ifco.taas.telemetry.infrastructure.out.persistence.repository;

import com.ifco.taas.telemetry.domain.model.RecordTelemetry;
import com.ifco.taas.telemetry.infrastructure.mappers.TelemetryMapper;
import com.ifco.taas.telemetry.infrastructure.out.persistence.entity.TelemetryEntity;
import com.ifco.taas.telemetry.infrastructure.out.persistence.jpa.TelemetryJpaRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TelemetryPersistenceAdapterTest {

    @Mock
    private TelemetryJpaRepository jpaRepository;

    @Mock
    private TelemetryMapper mapper;

    @InjectMocks
    private TelemetryPersistenceAdapter adapter;

    @Test
    void save_shouldMapAndSaveEntity() {
        // Given
        var domain = new RecordTelemetry(1L, 25.5, LocalDateTime.now());
        var entity = new TelemetryEntity();
        
        when(mapper.toEntity(domain)).thenReturn(entity);

        // When
        adapter.save(domain);

        // Then
        verify(mapper).toEntity(domain);
        verify(jpaRepository).save(entity);
    }
}
