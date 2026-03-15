package e2e.tests.owner;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import e2e.base.BaseE2ETest;
import e2e.pages.owner.EditOwnerPage;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.io.IOException;
import java.nio.file.*;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * E2E Test for: Edit Owner
 */
class EditOwnerE2ETest extends BaseE2ETest {

	private EditOwnerPage editPage;

	@BeforeEach
	void initPage() {
		// Testing with owner ID 1
		editPage = new EditOwnerPage(page, 1);
	}

	static Stream<Arguments> loadDatasets() throws IOException {
		Path dataFile = Path.of("src/test/resources/e2e/data/owner/edit_owner_valid.json");
		ObjectMapper mapper = new ObjectMapper();
		JsonNode root = mapper.readTree(dataFile.toFile());

		Stream.Builder<Arguments> builder = Stream.builder();
		for (JsonNode node : root) {
			builder.add(Arguments.of(node.get("name").asText(), node.get("test_data"), node.get("expected")));
		}
		return builder.build();
	}

	@Test
	@DisplayName("Edit Owner page loads with existing data")
	void pageLoadsWithData() {
		editPage.navigate(getBaseUrl());
		assertThat(page.url()).contains("/owners/1/edit");
		assertThat(editPage.getFirstName()).isNotEmpty();
		screenshot("edit_owner_loaded");
	}

	@ParameterizedTest(name = "Edit Owner Scenario: {0}")
	@MethodSource("loadDatasets")
	void testEditOwner(String name, JsonNode testData, JsonNode expected) {
		editPage.navigate(getBaseUrl());

		editPage.updateDetails(testData.get("first_name").asText(), testData.get("last_name").asText(),
				testData.get("address").asText(), testData.get("city").asText(), testData.get("telephone").asText());

		// Verify redirect to details
		assertThat(page.url()).matches(".*/owners/1(\\D.*|$)");
		assertThat(page.content()).contains(testData.get("first_name").asText());
		assertThat(page.content()).contains(testData.get("last_name").asText());

		screenshot("edit_owner_success_" + name.replaceAll("[^a-zA-Z0-9]", "_"));
	}

}
