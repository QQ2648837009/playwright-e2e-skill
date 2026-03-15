package e2e.pages.owner;

import com.microsoft.playwright.Page;
import e2e.base.BasePage;

/**
 * Page Object for: Edit Owner URL: /owners/{id}/edit
 */
public class EditOwnerPage extends BasePage {

	// ========== Selectors ==========
	private static final String FIRST_NAME = "#firstName";

	private static final String LAST_NAME = "#lastName";

	private static final String ADDRESS = "#address";

	private static final String CITY = "#city";

	private static final String TELEPHONE = "#telephone";

	private static final String UPDATE_BTN = "button[type='submit']";

	private int ownerId;

	public EditOwnerPage(Page page, int ownerId) {
		super(page);
		this.ownerId = ownerId;
	}

	@Override
	protected String getPath() {
		return "/owners/" + ownerId + "/edit";
	}

	// ========== Operations ==========

	public void updateDetails(String firstName, String lastName, String address, String city, String telephone) {
		fill(FIRST_NAME, firstName);
		fill(LAST_NAME, lastName);
		fill(ADDRESS, address);
		fill(CITY, city);
		fill(TELEPHONE, telephone);
		waitForNavigation(() -> click(UPDATE_BTN));
	}

	public String getFirstName() {
		return getInputValue(FIRST_NAME);
	}

}
