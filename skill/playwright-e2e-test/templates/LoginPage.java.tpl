package e2e.pages.login;

import com.microsoft.playwright.Page;
import e2e.base.BasePage;

/**
 * Login Page Object.
 *
 * Customize the selectors below to match your application's login page.
 * This page is used by BaseE2ETest to perform login and save session state.
 *
 * Template: Modify selectors and login() method to match your login form.
 */
public class LoginPage extends BasePage {

    // ========== Selectors (customize for your app) ==========
    private static final String USERNAME_INPUT = "#username";
    private static final String PASSWORD_INPUT = "#password";
    private static final String SUBMIT_BUTTON = "button[type='submit']";
    private static final String ERROR_MESSAGE = ".alert-danger";

    public LoginPage(Page page) {
        super(page);
    }

    @Override
    protected String getPath() {
        return "/login";
    }

    // ========== Actions ==========

    /**
     * Perform login with given credentials.
     */
    public void login(String username, String password) {
        fill(USERNAME_INPUT, username);
        fill(PASSWORD_INPUT, password);
        click(SUBMIT_BUTTON);
        page.waitForLoadState();
    }

    /**
     * Check if login error message is displayed.
     */
    public boolean hasError() {
        return isVisible(ERROR_MESSAGE);
    }

    /**
     * Get the error message text.
     */
    public String getErrorMessage() {
        return getText(ERROR_MESSAGE);
    }
}
