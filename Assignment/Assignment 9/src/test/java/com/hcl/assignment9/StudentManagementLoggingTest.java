package com.hcl.assignment9;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import com.hcl.assignment9.config.CorrelationIdFilter;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.context.ApplicationContext;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
class StudentManagementLoggingTest {
    private static final String CORRELATION_HEADER = "X-Correlation-ID";
    private static final String APPLICATION_LOGGER = "com.hcl.assignment9";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ApplicationContext applicationContext;

    @LocalServerPort
    private int serverPort;

    private Logger applicationLogger;
    private Level originalLevel;
    private ListAppender<ILoggingEvent> logCapture;

    @BeforeEach
    void captureApplicationLogs() {
        applicationLogger = (Logger) LoggerFactory.getLogger(APPLICATION_LOGGER);
        originalLevel = applicationLogger.getLevel();
        applicationLogger.setLevel(Level.TRACE);
        logCapture = new ListAppender<>();
        logCapture.start();
        applicationLogger.addAppender(logCapture);
    }

    @AfterEach
    void stopCapturingApplicationLogs() {
        applicationLogger.detachAppender(logCapture);
        logCapture.stop();
        applicationLogger.setLevel(originalLevel);
        assertNull(MDC.get(CorrelationIdFilter.MDC_KEY), "MDC correlation ID must be cleared after each request");
    }

    @Test
    @DisplayName("Application context starts successfully")
    void applicationStarts() {
        assertNotNull(applicationContext);
        assertTrue(serverPort > 0);
    }

    @Test
    @DisplayName("Request without correlation ID receives a generated ID")
    void generatesCorrelationId() throws Exception {
        String responseId = mockMvc.perform(get("/api/students"))
                .andExpect(status().isOk())
                .andExpect(header().exists(CORRELATION_HEADER))
                .andReturn().getResponse().getHeader(CORRELATION_HEADER);

        assertNotNull(responseId);
        assertTrue(isUuid(responseId));
        assertLogHasCorrelationId(responseId);
    }

    @Test
    @DisplayName("Valid incoming correlation ID is returned unchanged")
    void preservesValidCorrelationId() throws Exception {
        String requestId = "review-123_A";

        mockMvc.perform(get("/api/students").header(CORRELATION_HEADER, requestId))
                .andExpect(status().isOk())
                .andExpect(header().string(CORRELATION_HEADER, requestId));

        assertLogHasCorrelationId(requestId);
    }

    @Test
    @DisplayName("Invalid incoming correlation ID is replaced with a UUID")
    void replacesInvalidCorrelationId() throws Exception {
        String responseId = mockMvc.perform(get("/api/students").header(CORRELATION_HEADER, "bad id\r\n"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getHeader(CORRELATION_HEADER);

        assertNotNull(responseId);
        assertTrue(isUuid(responseId));
        assertFalse(responseId.contains("bad"));
    }

    @Test
    @DisplayName("Student CRUD endpoints return the expected responses")
    void supportsStudentCrud() throws Exception {
        String createBody = "{\"name\":\"Asha\",\"course\":\"Java\"}";
        String createResponse = mockMvc.perform(post("/api/students").contentType("application/json")
                        .content(createBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Asha"))
                .andExpect(jsonPath("$.course").value("Java"))
                .andReturn().getResponse().getContentAsString();
        Number idValue = com.jayway.jsonpath.JsonPath.read(createResponse, "$.id");
        long studentId = idValue.longValue();

        mockMvc.perform(get("/api/students/{id}", studentId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(studentId));
        mockMvc.perform(get("/api/students"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Asha"));
        mockMvc.perform(put("/api/students/{id}", studentId).contentType("application/json")
                        .content("{\"name\":\"Asha R\",\"course\":\"Spring\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.course").value("Spring"));
        mockMvc.perform(delete("/api/students/{id}", studentId)).andExpect(status().isNoContent());
        mockMvc.perform(get("/api/students/{id}", studentId)).andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Validation failure is logged without exposing submitted values")
    void logsValidationWithoutSensitiveValues() throws Exception {
        String passwordMarker = "Password-Sentinel-42";
        String tokenMarker = "Token-Sentinel-75";
        String personalMarker = "Private-Name-Sentinel";
        String body = "{\"name\":\"\",\"course\":\"Java\",\"password\":\"" + passwordMarker
                + "\",\"accessToken\":\"" + tokenMarker + "\",\"note\":\"" + personalMarker + "\"}";

        mockMvc.perform(post("/api/students").contentType("application/json").content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Invalid student request"));

        assertTrue(logCapture.list.stream().anyMatch(event -> event.getLevel() == Level.WARN
                && event.getFormattedMessage().contains("validation failed")));
        String capturedLogs = logCapture.list.stream().map(ILoggingEvent::getFormattedMessage)
                .reduce("", (left, right) -> left + " " + right);
        assertFalse(capturedLogs.contains(passwordMarker));
        assertFalse(capturedLogs.contains(tokenMarker));
        assertFalse(capturedLogs.contains(personalMarker));
    }

    @Test
    @DisplayName("Missing student is handled and logged as a warning")
    void handlesMissingStudent() throws Exception {
        mockMvc.perform(get("/api/students/99999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Student with id 99999 was not found"));

        assertTrue(logCapture.list.stream().anyMatch(event -> event.getLevel() == Level.WARN
                && event.getFormattedMessage().contains("student was not found")));
    }

    @Test
    @DisplayName("Actuator health, info, and metrics endpoints are available")
    void exposesSelectedActuatorEndpoints() throws Exception {
        mockMvc.perform(get("/actuator/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));
        mockMvc.perform(get("/actuator/info")).andExpect(status().isOk());
        mockMvc.perform(get("/actuator/metrics")).andExpect(status().isOk());
    }

    private boolean isUuid(String value) {
        try {
            UUID.fromString(value);
            return true;
        } catch (IllegalArgumentException exception) {
            return false;
        }
    }

    private void assertLogHasCorrelationId(String correlationId) {
        assertTrue(logCapture.list.stream().anyMatch(event -> correlationId.equals(
                event.getMDCPropertyMap().get(CorrelationIdFilter.MDC_KEY))));
    }
}
