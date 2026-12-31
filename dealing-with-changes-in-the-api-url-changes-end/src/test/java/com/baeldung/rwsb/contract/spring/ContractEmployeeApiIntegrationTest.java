package com.baeldung.rwsb.contract.spring;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.webtestclient.autoconfigure.AutoConfigureWebTestClient;
import org.springframework.test.web.reactive.server.WebTestClient;

@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
@AutoConfigureWebTestClient
public class ContractEmployeeApiIntegrationTest {

    @Autowired
    WebTestClient webClient;
    // GET - single

    @Test
    void givenPreloadedData_whenGetSingleWorker_thenResponseContainsFields() {
        webClient.get()
            .uri("/workers/1")
            .exchange()
            .expectStatus()
            .isOk()
            .expectBody()
            .jsonPath("$.id")
            .value(Long.class, id -> assertThat(id).isEqualTo(1L))
            .jsonPath("$.firstName")
            .exists()
            .jsonPath("$.email")
            .isEqualTo("john@test.com");
    }

    @Test
    void givenPreloadedData_whenGetSingleEmployee_thenResponseContainsFields() {
        webClient.get()
            .uri("/employees/1")
            .exchange()
            .expectStatus()
            .isOk()
            .expectBody()
            .jsonPath("$.id")
            .value(Long.class, id -> assertThat(id).isEqualTo(1L))
            .jsonPath("$.firstName")
            .exists()
            .jsonPath("$.email")
            .isEqualTo("john@test.com");
    }
}
