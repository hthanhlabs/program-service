package com.thanhnguyen.programservice;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.client.RestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.test.context.ActiveProfiles;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import java.util.Map;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {
        "spring.datasource.driver-class-name=org.postgresql.Driver",
        "spring.jpa.database-platform=org.hibernate.dialect.PostgreSQLDialect",
        "spring.flyway.locations=classpath:db/migration"
})
@AutoConfigureRestTestClient
@ActiveProfiles("test")
@Testcontainers(disabledWithoutDocker = true)
class ProgramApiIntegrationTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:17-alpine");

    @Autowired
    private RestTestClient client;

    @Test
    void createWithoutAdminRoleReturns403() {
        Map<String, Object> payload = Map.of(
                "code", "IT201", "name", "Cong nghe thong tin", "admissionYear", 2027, "quota", 100);

        client.post().uri("/api/programs")
                .header("X-User-Roles", "ROLE_USER")
                .body(payload)
                .exchange()
                .expectStatus().isEqualTo(403);
    }

    @Test
    void createWithAdminRoleSucceedsThenDuplicateReturns409() {
        Map<String, Object> payload = Map.of(
                "code", "IT202", "name", "Cong nghe thong tin", "admissionYear", 2027, "quota", 100);

        client.post().uri("/api/programs")
                .header("X-User-Roles", "ROLE_ADMIN")
                .body(payload)
                .exchange()
                .expectStatus().isEqualTo(201);

        client.post().uri("/api/programs")
                .header("X-User-Roles", "ROLE_ADMIN")
                .body(payload)
                .exchange()
                .expectStatus().isEqualTo(409);
    }

    @Test
    void getByIdNotFoundReturns404() {
        client.get().uri("/api/programs/00000000-0000-0000-0000-000000000000")
                .exchange()
                .expectStatus().isEqualTo(404);
    }
}
