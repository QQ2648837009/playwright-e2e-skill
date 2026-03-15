package e2e.pages.owner;

import com.microsoft.playwright.Page;
import e2e.base.BasePage;

/**
 * Page Object for: Create Owner
 * URL: /owners/new
 *
 * Example from Spring PetClinic project.
 * Demonstrates a typical form page with input fields and submit button.
 */
public class CreateOwnerPage extends BasePage {

    // ========== Selectors ==========
    private static final String FIRST_NAME = "#firstName";
    private static final String LAST_NAME = "#lastName";
    private static final String ADDRESS = "#address";
    private static final String CITY = "#city";
    private static final String TELEPHONE = "#telephone";
    private static final String SUBMIT_BTN = "button[type='submit']";

    // Detail page selectors (after successful creation)
    private static final String OWNER_NAME = "table[class='table table-striped'] tr:first-child td";
    private static final String OWNER_ADDRESS = "table[class='table table-striped'] tr:nth-child(2) td";
    private static final String OWNER_CITY = "table[class='table table-striped'] tr:nth-child(3) td";
    private static final String OWNER_TELEPHONE = "table[class='table table-striped'] tr:nth-child(4) td";

    public CreateOwnerPage(Page page) {
        super(page);
    }

    @Override
    protected String getPath() {
        return "/owners/new";
    }

    // ========== Form Operations ==========

    /**
     * Fill the owner creation form.
     */
    public void fillForm(String firstName, String lastName, String address, String city, String telephone) {
        fill(FIRST_NAME, firstName);
        fill(LAST_NAME, lastName);
        fill(ADDRESS, address);
        fill(CITY, city);
        fill(TELEPHONE, telephone);
    }

    /**
     * Submit the form.
     */
    public void submitForm() {
        click(SUBMIT_BTN);
        page.waitForLoadState();
    }

    /**
     * Create a new owner (fill + submit).
     */
    public void createOwner(String firstName, String lastName, String address, String city, String telephone) {
        navigate(page.url().split("/owners")[0]); // use current base url
        fillForm(firstName, lastName, address, city, telephone);
        submitForm();
    }

    // ========== Read Operations (Owner Detail Page) ==========

    /**
     * Get the owner name displayed on the detail page.
     */
    public String getOwnerName() {
        return getText(OWNER_NAME);
    }

    /**
     * Get the owner address displayed on the detail page.
     */
    public String getOwnerAddress() {
        return getText(OWNER_ADDRESS);
    }

    /**
     * Get the owner city displayed on the detail page.
     */
    public String getOwnerCity() {
        return getText(OWNER_CITY);
    }

    /**
     * Get the owner telephone displayed on the detail page.
     */
    public String getOwnerTelephone() {
        return getText(OWNER_TELEPHONE);
    }

    // ========== Validation ==========

    /**
     * Check if form validation error is shown.
     */
    public boolean hasValidationError() {
        return isVisible(".help-inline") || isVisible(".form-group.has-error");
    }
}
