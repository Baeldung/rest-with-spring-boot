package com.baeldung.rwsb.integration;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.webtestclient.autoconfigure.AutoConfigureWebTestClient;
import org.springframework.test.web.reactive.server.WebTestClient;

import com.baeldung.rwsb.web.dto.WorkerDto;

import reactor.core.publisher.Mono;

@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
@AutoConfigureWebTestClient
public class RwsbAppWorkerIntegrationTest {

    @Autowired
    WebTestClient webClient;

    // GET - by id

    @Test
    void givenPreloadedData_whenGetWorker_thenOk() {
        webClient.get()
            .uri("/workers/1")
            .exchange()
            .expectStatus()
            .isOk()
            .expectBody()
            .jsonPath("$.id")
            .isEqualTo(1L)
            .jsonPath("$.email")
            .isNotEmpty()
            .jsonPath("$.firstName")
            .isNotEmpty()
            .jsonPath("$.lastName")
            .isNotEmpty();
    }

    // POST - new

    @Test
    void whenCreateNewWorker_thenCreated() {
        WorkerDto newWorkerBody = new WorkerDto(null, "test@testemail.com", "Test First Name", "Test Last Name");

        webClient.post()
            .uri("/workers")
            .body(Mono.just(newWorkerBody), WorkerDto.class)
            .exchange()
            .expectStatus()
            .isCreated()
            .expectBody()
            .jsonPath("$.id")
            .value((Integer id) -> assertThat(id).isGreaterThan(1))
            .jsonPath("$.email")
            .isEqualTo("test@testemail.com")
            .jsonPath("$.firstName")
            .isEqualTo("Test First Name")
            .jsonPath("$.lastName")
            .isEqualTo("Test Last Name");
    }

    @Test
    void whenCreateNewWorkerPresentingExistingId_thenCreatedWithoutModifyingExistingWorker() {
        WorkerDto newWorkerBody = new WorkerDto(1L, "test2@testemail.com", "Test First Name 2", "Test Last Name 2");

        webClient.post()
            .uri("/workers")
            .body(Mono.just(newWorkerBody), WorkerDto.class)
            .exchange()
            .expectStatus()
            .isCreated()
            .expectBody()
            .jsonPath("$.id")
            .value((Integer id) -> assertThat(id).isGreaterThan(1))
            .jsonPath("$.email")
            .isEqualTo("test2@testemail.com")
            .jsonPath("$.firstName")
            .isEqualTo("Test First Name 2")
            .jsonPath("$.lastName")
            .isEqualTo("Test Last Name 2");
    }

    @Test
    void whenCreateNewWorkerUsingExistingEmail_thenServerError() {
        WorkerDto newWorkerBody = new WorkerDto(null, "test3@testemail.com", "Test First Name 3", "Test Last Name 3");

        webClient.post()
            .uri("/workers")
            .body(Mono.just(newWorkerBody), WorkerDto.class)
            .exchange()
            .expectStatus()
            .isCreated()
            .expectBody()
            .jsonPath("$.id")
            .value((Integer id) -> assertThat(id).isGreaterThan(1));

        WorkerDto newDuplicatedEmailWorkerBody = new WorkerDto(null, "test3@testemail.com", "Test First Name 4", "Test Last Name 4");

        webClient.post()
            .uri("/workers")
            .body(Mono.just(newDuplicatedEmailWorkerBody), WorkerDto.class)
            .exchange()
            .expectStatus()
            .is5xxServerError()
            .expectBody()
            .jsonPath("$.error")
            .isNotEmpty();
    }

    @Test
    void whenCreateNewWorkerWithInvalidFields_thenBadRequest() {
        // null email
        WorkerDto nullEmailWorkerBody = new WorkerDto(null, null, "Test First Name 3", "Test Last Name 3");

        webClient.post()
            .uri("/workers")
            .body(Mono.just(nullEmailWorkerBody), WorkerDto.class)
            .exchange()
            .expectStatus()
            .isBadRequest();

        // invalid email
        WorkerDto invalidEmailWorkerBody = new WorkerDto(null, "notanemail", "Test First Name 3", "Test Last Name 3");

        webClient.post()
            .uri("/workers")
            .body(Mono.just(invalidEmailWorkerBody), WorkerDto.class)
            .exchange()
            .expectStatus()
            .isBadRequest();
    }

    // PUT - update

    @Test
    void givenPreloadedData_whenUpdateExistingWorker_thenOkWithSupportedFieldUpdated() {
        WorkerDto updatedWorkerBody = new WorkerDto(null, "updated@email.com", "Updated First Name", "Updated Last Name");

        webClient.put()
            .uri("/workers/1")
            .body(Mono.just(updatedWorkerBody), WorkerDto.class)
            .exchange()
            .expectStatus()
            .isOk()
            .expectBody()
            .jsonPath("$.id")
            .isEqualTo(1L)
            .jsonPath("$.email")
            .value((String email) -> assertThat(email).isNotEqualTo("updated@email.com"))
            .jsonPath("$.firstName")
            .isEqualTo("Updated First Name")
            .jsonPath("$.lastName")
            .isEqualTo("Updated Last Name");
    }

    @Test
    void givenPreloadedData_whenUpdateExistingWorkerWithoutEmail_thenOkWithSupportedFieldUpdated() {
        WorkerDto updatedWorkerBody = new WorkerDto(null, null, "Updated First Name", "Updated Last Name");

        webClient.put()
            .uri("/workers/1")
            .body(Mono.just(updatedWorkerBody), WorkerDto.class)
            .exchange()
            .expectStatus()
            .isOk()
            .expectBody()
            .jsonPath("$.id")
            .isEqualTo(1L)
            .jsonPath("$.email")
            .value((String email) -> assertThat(email).isNotBlank())
            .jsonPath("$.firstName")
            .isEqualTo("Updated First Name")
            .jsonPath("$.lastName")
            .isEqualTo("Updated Last Name");
    }

    @Test
    void whenCreateNewWorkerWithBadEmail_thenError() {
        WorkerDto newWorkerBody = new WorkerDto(null, "testAttest.com", "Test", "Test");

        webClient.post()
            .uri("/workers")
            .body(Mono.just(newWorkerBody), WorkerDto.class)
            .exchange()
            .expectStatus()
            .is4xxClientError()
            .expectBody()
            .jsonPath("$.errors..field")
            .value((List<String> fields) -> assertThat(fields).contains("email"))
            .jsonPath("$.errors..defaultMessage")
            .value((List<String> defaultMessages) -> assertThat(defaultMessages).contains("You must provide a valid email address"));
    }
}
