package com.baeldung.rwsb.contract.spring;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.webtestclient.autoconfigure.AutoConfigureWebTestClient;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.test.web.reactive.server.WebTestClient;
import org.springframework.util.FileCopyUtils;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.node.ObjectNode;

@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
@AutoConfigureWebTestClient
public class ContractTestingCampaignApiIntegrationTest {

    @Autowired
    WebTestClient webClient;

    @Value("classpath:campaign-2.json")
    Resource resource;

    @Value("classpath:campaign-template-3.json")
    Resource templateResource;

    // GET - single

    @Test
    void givenPreloadedData_whenGetSingleCampaign_thenResponseContainsFields() {
        // Campaign 1 id: ebcbeadc-c7de-45ec-8c45-7d23a2554cc6
        webClient.get()
            .uri("/campaigns/ebcbeadc-c7de-45ec-8c45-7d23a2554cc6")
            .exchange()
            .expectStatus()
            .isOk()
            .expectBody()
            .jsonPath("$.id")
            .isEqualTo("ebcbeadc-c7de-45ec-8c45-7d23a2554cc6")
            .jsonPath("$.name")
            .exists()
            .jsonPath("$.tasks..name")
            .value((List<String> names) -> assertThat(names).contains("Task 1"));
    }

    // GET - list

    @Test
    void givenPreloadedData_whenGetListCampaigns_thenResponseContainsFields() {
        webClient.get()
            .uri("/campaigns")
            .exchange()
            .expectStatus()
            .isOk()
            .expectBody()
            .jsonPath("$..code")
            .value((List<String> codes) -> assertThat(codes).contains("C1", "C2"))
            .jsonPath("$.length()")
            .value((Integer length) -> assertThat(length).isGreaterThanOrEqualTo(3));
    }

    // GET - error response

    @Test
    void givenPreloadedData_whenGetNonExistingCampaignCampaign_then404ResponseWithErrorFields() {
        webClient.get()
            .uri("/campaigns/" + UUID.randomUUID()
                .toString())
            .exchange()
            .expectStatus()
            .isNotFound()
            .expectBody()
            .jsonPath("$.title")
            .exists();

    }

    // POST - create

    @Test
    void whenCreateNewCampaignFromJsonString_thenCreatedAndResponseFieldsMatch() {
        String newCampaignJsonBody = generateCampaignJson("TEST-C-CAMPAIGN-NEW-JSON-1");

        webClient.post()
            .uri("/campaigns")
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(newCampaignJsonBody)
            .exchange()
            .expectStatus()
            .isCreated()
            .expectBody()
            .jsonPath("$.id")
            .value((String id) -> assertThat(id).isNotBlank())
            .jsonPath("$.code")
            .isEqualTo("TEST-C-CAMPAIGN-NEW-JSON-1")
            .jsonPath("$.name")
            .isEqualTo("Test - New JSON Campaign 1")
            .jsonPath("$.description")
            .isEqualTo("Description of new JSON test campaign 1")
            .jsonPath("$.tasks")
            .isEmpty();
    }

    @Test
    void whenCreateNewCampaignFromJsonFile_thenCreatedAndResponseFieldsMatch() throws Exception {
        String newCampaignJsonBody = generateStaticCampaignJsonFromFile();

        webClient.post()
            .uri("/campaigns")
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(newCampaignJsonBody)
            .exchange()
            .expectStatus()
            .isCreated()
            .expectBody()
            .jsonPath("$.id")
            .value((String id) -> assertThat(id).isNotBlank())
            .jsonPath("$.code")
            .isEqualTo("TEST-CAMPAIGN-NEW-STATIC-JSON-2")
            .jsonPath("$.name")
            .isEqualTo("Test - New Static JSON Campaign 2")
            .jsonPath("$.description")
            .isEqualTo("Description of new static JSON test campaign 2")
            .jsonPath("$.tasks")
            .isEmpty();
    }

    @Test
    void whenCreateNewCampaignFromJsonPatternFile_thenCreatedAndResponseFieldsMatch() throws Exception {
        String newCampaignJsonBody = generateCampaignJsonFromTemplateFile("TEST-C-CAMPAIGN-NEW-JSON-3", "Test - New JSON Campaign 3", null);

        webClient.post()
            .uri("/campaigns")
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(newCampaignJsonBody)
            .exchange()
            .expectStatus()
            .isCreated()
            .expectBody()
            .jsonPath("$.id")
            .value((String id) -> assertThat(id).isNotBlank())
            .jsonPath("$.code")
            .isEqualTo("TEST-C-CAMPAIGN-NEW-JSON-3")
            .jsonPath("$.name")
            .isEqualTo("Test - New JSON Campaign 3")
            .jsonPath("$.description")
            .isEqualTo("Template description")
            .jsonPath("$.tasks")
            .isEmpty();
    }

    private static String generateCampaignJson(String code) {
        return """
            {
              "code": "%s",
              "name": "Test - New JSON Campaign 1",
              "description": "Description of new JSON test campaign 1"
            }
            """.formatted(code);
    }

    private String generateStaticCampaignJsonFromFile() throws Exception {
        Reader reader = new InputStreamReader(resource.getInputStream(), StandardCharsets.UTF_8);
        return FileCopyUtils.copyToString(reader);
    }

    private String generateCampaignJsonFromTemplateFile(String code, String name, String description) throws Exception {
        Reader reader = new InputStreamReader(templateResource.getInputStream(), StandardCharsets.UTF_8);
        String campaignTemplate = FileCopyUtils.copyToString(reader);
        JsonNode node = new ObjectMapper().readTree(campaignTemplate);
        ObjectNode objectNode = ((ObjectNode) node);
        objectNode.put("code", code);
        if (name != null)
            objectNode.put("name", name);
        if (description != null)
            objectNode.put("description", description);
        return objectNode.toString();
    }

}
