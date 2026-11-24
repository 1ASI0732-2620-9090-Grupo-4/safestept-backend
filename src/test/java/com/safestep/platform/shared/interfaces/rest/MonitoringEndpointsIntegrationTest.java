package com.safestep.platform.shared.interfaces.rest;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalManagementPort;
import org.springframework.boot.test.web.server.LocalServerPort;

/**
 * Verifies the monitoring surface that Prometheus scrapes (7.4): metrics and health are published on the management
 * port only, and nothing else of Actuator is exposed.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class MonitoringEndpointsIntegrationTest {

    private final HttpClient httpClient = HttpClient.newHttpClient();

    @LocalServerPort
    private int apiPort;

    @LocalManagementPort
    private int managementPort;

    private HttpResponse<String> get(int port, String path) throws Exception {
        var request = HttpRequest.newBuilder(URI.create("http://localhost:" + port + path)).build();
        return httpClient.send(request, HttpResponse.BodyHandlers.ofString());
    }

    @Test
    @DisplayName("Prometheus endpoint should publish JVM metrics labelled with the application name")
    void prometheusEndpoint_PublishesJvmMetrics() throws Exception {
        // Act
        var response = get(managementPort, "/actuator/prometheus");

        // Assert
        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(response.body()).contains("jvm_memory_used_bytes").contains("application=\"safestep-api\"");
    }

    @Test
    @DisplayName("Prometheus endpoint should count the HTTP requests served by the API")
    void prometheusEndpoint_CountsApiRequests() throws Exception {
        // Arrange: one request to the public API so that the HTTP server metrics exist
        get(apiPort, "/v3/api-docs");

        // Act: the timer is recorded once the response has been written, so it may appear a moment after the call
        var body = "";
        for (var attempt = 0; attempt < 20 && !body.contains("http_server_requests_seconds_count"); attempt++) {
            Thread.sleep(250);
            body = get(managementPort, "/actuator/prometheus").body();
        }

        // Assert
        assertThat(body).contains("http_server_requests_seconds_count").contains("http_server_requests_seconds_bucket");
    }

    @Test
    @DisplayName("Health endpoint should report UP without exposing details")
    void healthEndpoint_ReportsUpWithoutDetails() throws Exception {
        // Act
        var response = get(managementPort, "/actuator/health");

        // Assert
        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(response.body()).contains("\"status\":\"UP\"").doesNotContain("components");
    }

    @Test
    @DisplayName("Actuator endpoints that are not needed for monitoring should not be exposed")
    void otherActuatorEndpoints_AreNotExposed() throws Exception {
        for (var path : new String[] {"/actuator/env", "/actuator/beans", "/actuator/heapdump"}) {
            // Act
            var response = get(managementPort, path);

            // Assert: anonymous callers are rejected (401) and even authenticated ones would get 404, not data
            assertThat(response.statusCode()).as("status of " + path).isIn(401, 404);
        }
    }

    @Test
    @DisplayName("Metrics should not be reachable through the public API port")
    void publicApiPort_DoesNotServeMetrics() throws Exception {
        // Act
        var response = get(apiPort, "/actuator/prometheus");

        // Assert
        assertThat(response.statusCode()).isIn(401, 404);
        assertThat(response.body()).doesNotContain("jvm_memory_used_bytes");
    }
}
