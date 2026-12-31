package com.baeldung.rwsb.endtoend.spring;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.webtestclient.autoconfigure.AutoConfigureWebTestClient;
import org.springframework.test.web.reactive.server.WebTestClient;

@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
@AutoConfigureWebTestClient
public class OpenApiDocumentationEndToEndApiIntegrationTest {

    @Autowired
    WebTestClient webClient;

    @Test
    void whenGetApiDocs_thenOpenApiDescriptionIsServed() {
        webClient.get()
            .uri("/v3/api-docs")
            .exchange()
            .expectStatus()
            .isOk()
            .expectBody()
            .jsonPath("$.paths['/workers/{id}'].get.tags[0]")
            .isEqualTo("worker-controller");
    }

    @Test
    void whenGetApiDocsYaml_thenOpenApiDescriptionIsServed() {
        webClient.get()
            .uri("/v3/api-docs.yaml")
            .exchange()
            .expectStatus()
            .isOk();
    }
}
