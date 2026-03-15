package e2e.tests.pet;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import e2e.base.BaseE2ETest;
import e2e.pages.pet.AddPetPage;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.io.IOException;
import java.nio.file.*;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * E2E Test for: Add Pet
 */
class AddPetE2ETest extends BaseE2ETest {

	private AddPetPage petPage;

	@BeforeEach
	void initPage() {
		// Testing for owner ID 1
		petPage = new AddPetPage(page, 1);
	}

	static Stream<Arguments> loadDatasets() throws IOException {
		Path dataFile = Path.of("src/test/resources/e2e/data/pet/add_pet_valid.json");
		ObjectMapper mapper = new ObjectMapper();
		JsonNode root = mapper.readTree(dataFile.toFile());

		Stream.Builder<Arguments> builder = Stream.builder();
		for (JsonNode node : root) {
			builder.add(Arguments.of(node.get("name").asText(), node.get("test_data"), node.get("expected")));
		}
		return builder.build();
	}

	@Test
	@DisplayName("Add Pet page loads successfully")
	void pageLoads() {
		petPage.navigate(getBaseUrl());
		assertThat(page.url()).contains("/owners/1/pets/new");
		screenshot("add_pet_loaded");
	}

	@ParameterizedTest(name = "Add Pet Scenario: {0}")
	@MethodSource("loadDatasets")
	void testAddPet(String name, JsonNode testData, JsonNode expected) {
		petPage.navigate(getBaseUrl());

		petPage.addPet(testData.get("pet_name").asText(), testData.get("birth_date").asText(),
				testData.get("pet_type").asText());

		// Verify redirect to owner details and pet presence
		assertThat(page.url()).matches(".*/owners/1(\\D.*|$)");
		assertThat(page.content()).contains(testData.get("pet_name").asText());

		screenshot("add_pet_success_" + name.replace(" ", "_"));
	}

}
