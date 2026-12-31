package com.baeldung.rwsb.contract;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.List;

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
public class ContractCampaignApiIntegrationTest {

    @Autowired
    WebTestClient webClient;

    @Value("classpath:campaign-template-v1.json")
    Resource templateResource;

    @Test
    void givenPreloadedData_whenGetCampaigns_thenResponseFieldsMatch() {
        webClient.get()
            .uri("/campaigns")
            .exchange()
            .expectStatus()
            .isOk()
            .expectBody()
            .jsonPath("$[?(@.code == 'C1')].tasks.length()")
            // .isEqualTo(3) -> we have to be more flexible due to concurrent tests running on the same data
            .value((List<Integer> taskCounts) -> assertThat(taskCounts).allMatch(count -> count >= 3))
            .jsonPath("$[?(@.code == 'C1')].tasks[?(@.name == 'Task 2')].description")
            .isEqualTo("Task 2 Description")
            .jsonPath("$..tasks..name")
            .value((List<String> names) -> assertThat(names).contains("Task 1", "Task 2", "Task 3", "Task 4"));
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
            .value((Integer id) -> assertThat(id).isGreaterThan(3))
            .jsonPath("$.code")
            .isEqualTo("TEST-C-CAMPAIGN-NEW-JSON-3")
            .jsonPath("$.name")
            .isEqualTo("Test - New JSON Campaign 3")
            .jsonPath("$.description")
            .isEqualTo("Template description")
            .jsonPath("$.tasks")
            .isEmpty();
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
