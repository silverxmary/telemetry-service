package com.ifco.taas.telemetry.infrastructure;

import com.ifco.taas.telemetry.AbstractBaseTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@AutoConfigureMockMvc
class OpenApiGeneratorTest extends AbstractBaseTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void generateOpenApiSpec() throws Exception {
        byte[] response = mockMvc.perform(get("/api-docs.yaml"))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsByteArray();

        Path path = Paths.get("docs", "openapi");

        Files.createDirectories(path);
        Files.write(path.resolve("openapi.yaml"), response);

        System.out.println("OpenAPI spec generated at: " + path.toAbsolutePath().resolve("openapi.yaml"));
    }
}