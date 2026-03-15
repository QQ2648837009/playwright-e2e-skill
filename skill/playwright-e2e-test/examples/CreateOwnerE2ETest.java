package e2e.tests.owner;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import e2e.base.BaseE2ETest;
import e2e.pages.owner.CreateOwnerPage;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.io.IOException;
import java.nio.file.*;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * E2E Test for: Create Owner
 * Tests the complete owner creation workflow.
 *
 * Example from Spring PetClinic project.
 */
class CreateOwnerE2ETest extends BaseE2ETest {

    private CreateOwnerPage ownerPage;

    @BeforeEach
    void initPage() {
        ownerPage = new CreateOwnerPage(page);
    }

    // ========== Data Provider ==========

    static Stream<Arguments> loadDatasets() throws IOException {
        Path dataDir = Path.of("src/test/resources/e2e/data/owner");
        ObjectMapper mapper = new ObjectMapper();

        return Files.list(dataDir)
                .filter(f -> f.toString().endsWith(".json"))
                .filter(f -> f.getFileName().toString().startsWith("create_owner"))
                .sorted()
                .map(f -> {
                    try {
                        JsonNode root = mapper.readTree(f.toFile());
                        return Arguments.of(
                                root.get("name").asText(),
                                root.get("test_data"),
                                root.get("expected")
                        );
                    } catch (IOException e) {
                        throw new RuntimeException("Failed to load dataset: " + f, e);
                    }
                });
    }

    // ========== Tests ==========

    @Test
    @DisplayName("Create Owner page loads successfully")
    void pageLoads() {
        ownerPage.navigate(getBaseUrl());

        assertThat(page.url()).contains("/owners/new");
        screenshot("create_owner_loaded");
    }

    @ParameterizedTest(name = "Create Owner: {0}")
    @MethodSource("loadDatasets")
    void testCreateOwner(String name, JsonNode testData, JsonNode expected) {
        ownerPage.navigate(getBaseUrl());

        // Fill the form with test data
        ownerPage.fillForm(
                testData.get("first_name").asText(),
                testData.get("last_name").asText(),
                testData.get("address").asText(),
                testData.get("city").asText(),
                testData.get("telephone").asText()
        );

        ownerPage.submitForm();

        // Verify expected results
        boolean expectSuccess = expected.get("success").asBoolean();
        if (expectSuccess) {
            // Should redirect to owner detail page
            assertThat(page.url()).contains(expected.get("url_contains").asText());

            // Verify page content
            if (expected.has("page_contains")) {
                String expectedText = expected.get("page_contains").asText();
                assertThat(page.content()).contains(expectedText);
            }
        } else {
            // Should stay on form page with validation errors
            assertThat(page.url()).contains("/owners/new");
            assertThat(ownerPage.hasValidationError()).isTrue();
        }

        screenshot("create_owner_" + name.replaceAll("[^a-zA-Z0-9]", "_"));
    }

    @Test
    @DisplayName("Form validation - submit empty form")
    void formValidationEmpty() {
        ownerPage.navigate(getBaseUrl());

        // Submit without filling anything
        ownerPage.submitForm();

        // Should show validation errors (HTML5 required or server-side)
        screenshot("create_owner_validation_empty");
    }
}
