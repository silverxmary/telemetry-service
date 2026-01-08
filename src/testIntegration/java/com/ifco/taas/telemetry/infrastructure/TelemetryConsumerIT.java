package com.ifco.taas.telemetry.infrastructure;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ifco.taas.telemetry.AbstractBaseTest;
import com.ifco.taas.telemetry.domain.model.DeviceStatus;
import com.ifco.taas.telemetry.infrastructure.dto.TelemetryRecordedEvent;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.kafka.core.KafkaTemplate;
import org.testcontainers.shaded.org.awaitility.Awaitility;

import java.time.Duration;
import java.time.LocalDateTime;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

class TelemetryConsumerIT extends AbstractBaseTest {

    @Autowired
    private KafkaTemplate<String, Object> kafkaTemplate;

    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    @Autowired
    private ObjectMapper objectMapper;

    @BeforeEach
    void cleanRedis() {
        redisTemplate.getConnectionFactory().getConnection().serverCommands().flushAll();
    }

    @Test
    @DisplayName("Cosume an envent and store in redis projection")
    void shouldCreateDeviceStatusInRedisWhenKafkaEventReceived() {
        // GIVEN
        Long deviceId = 202L;
        Double temperature = 22.5;
        String now = "2025-01-31T10:00:00";

        TelemetryRecordedEvent event = new TelemetryRecordedEvent(deviceId, temperature, now);

        // WHEN
        kafkaTemplate.send("telemetry-recorded", String.valueOf(deviceId), event);

        // THEN
        String HASH_KEY = "device_status";

        Awaitility.await()
                .atMost(Duration.ofSeconds(10))
                .pollInterval(Duration.ofMillis(500))
                .untilAsserted(() -> {
                    Object data = redisTemplate.opsForHash().get(HASH_KEY, deviceId.toString());

                    assertThat(data).as("redis data is null").isNotNull();

                    DeviceStatus status = objectMapper.readValue(data.toString(), DeviceStatus.class);

                    assertThat(status.deviceId()).isEqualTo(deviceId);
                    assertThat(status.lastTemperature()).isEqualTo(temperature);
                    assertThat(status.lastUpdate()).isEqualTo(LocalDateTime.parse(now));
                });
    }

    @Test
    @DisplayName("Consume more than one event and keep the one with newest received date")
    void shouldKeepLatestStatusForMultipleDevices() {
        // GIVEN: dates Device 1
        Long dev1 = 1L;
        String dev1_old = "2025-01-31T10:00:00";
        String dev1_latest = "2025-01-31T12:00:00"; //to keep

        // GIVEN: dates Device 2
        Long dev2 = 2L;
        String dev2_1 = "2025-01-31T08:00:00";
        String dev2_2 = "2025-01-31T09:00:00";
        String dev2_latest = "2025-01-31T11:00:00"; // to keep

        // WHEN
        kafkaTemplate.send("telemetry-recorded", dev1.toString(), new TelemetryRecordedEvent(dev1, 20.0, dev1_latest));
        kafkaTemplate.send("telemetry-recorded", dev1.toString(), new TelemetryRecordedEvent(dev1, 15.0, dev1_old));

        // WHEN
        kafkaTemplate.send("telemetry-recorded", dev2.toString(), new TelemetryRecordedEvent(dev2, 10.0, dev2_1));
        kafkaTemplate.send("telemetry-recorded", dev2.toString(), new TelemetryRecordedEvent(dev2, 15.0, dev2_2));
        kafkaTemplate.send("telemetry-recorded", dev2.toString(), new TelemetryRecordedEvent(dev2, 30.0, dev2_latest));

        // THEN
        String HASH_KEY = "device_status";

        Awaitility.await()
                .atMost(Duration.ofSeconds(15))
                .untilAsserted(() -> {
                    // Device 1
                    Object data1 = redisTemplate.opsForHash().get(HASH_KEY, dev1.toString());
                    assertThat(data1).isNotNull();
                    DeviceStatus status1 = objectMapper.readValue(data1.toString(), DeviceStatus.class);
                    assertThat(status1.lastTemperature()).isEqualTo(20.0);
                    assertThat(status1.lastUpdate()).isEqualTo(LocalDateTime.parse(dev1_latest));

                    // Device 2
                    Object data2 = redisTemplate.opsForHash().get(HASH_KEY, dev2.toString());
                    assertThat(data2).isNotNull();
                    DeviceStatus status2 = objectMapper.readValue(data2.toString(), DeviceStatus.class);
                    assertThat(status2.lastTemperature()).isEqualTo(30.0);
                    assertThat(status2.lastUpdate()).isEqualTo(LocalDateTime.parse(dev2_latest));
                });
    }
}