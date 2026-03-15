package e2e.pages.pet;

import com.microsoft.playwright.Page;
import e2e.base.BasePage;

/**
 * Page Object for: Add Pet URL: /owners/{id}/pets/new
 */
public class AddPetPage extends BasePage {

	// ========== Selectors ==========
	private static final String NAME_INPUT = "#name";

	private static final String BIRTH_DATE_INPUT = "#birthDate";

	private static final String TYPE_SELECT = "#type";

	private static final String SUBMIT_BTN = "button[type='submit']";

	private final int ownerId;

	public AddPetPage(Page page, int ownerId) {
		super(page);
		this.ownerId = ownerId;
	}

	@Override
	protected String getPath() {
		return "/owners/" + ownerId + "/pets/new";
	}

	// ========== Operations ==========

	public void addPet(String name, String birthDate, String type) {
		fill(NAME_INPUT, name);
		fill(BIRTH_DATE_INPUT, birthDate);
		selectOption(TYPE_SELECT, type);
		waitForNavigation(() -> click(SUBMIT_BTN));
	}

}
