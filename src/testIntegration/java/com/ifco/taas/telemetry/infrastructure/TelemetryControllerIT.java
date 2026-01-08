package com.ifco.taas.telemetry.infrastructure;

import com.ifco.taas.telemetry.AbstractBaseTest;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.skyscreamer.jsonassert.JSONAssert;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.kafka.test.utils.KafkaTestUtils;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Duration;
import java.util.Collections;
import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@AutoConfigureMockMvc
class TelemetryControllerIT extends AbstractBaseTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    @DisplayName("Save telemetry in db and publish a message")
    void shouldPublishExpectedJsonToKafka() throws Exception {

        Map<String, Object> consumerProps =
                KafkaTestUtils.consumerProps(
                        kafka.getBootstrapServers(),
                        "test-group",
                        "true"
                );

        KafkaConsumer<String, String> testConsumer =
                new KafkaConsumer<>(
                        consumerProps,
                        new StringDeserializer(),
                        new StringDeserializer()
                );

        testConsumer.subscribe(Collections.singletonList("telemetry-recorded"));

        String requestJson = """
                {
                    "deviceId": 101,
                    "measurement": 28.4,
                    "date": "2025-01-31T15:30:00"
                }
                """;

        mockMvc.perform(post("/api/v1/telemetry")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isAccepted());

        ConsumerRecord<String, String> received =
                KafkaTestUtils.getSingleRecord(
                        testConsumer,
                        "telemetry-recorded",
                        Duration.ofSeconds(5)
                );

        String expectedKafkaJson = """
                {
                    "deviceId": 101,
                    "temperature": 28.4,
                    "occurredAt": "2025-01-31T15:30:00"
                }
                """;

        JSONAssert.assertEquals(expectedKafkaJson, received.value(), false);

        testConsumer.close();
    }
}