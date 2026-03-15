package e2e.base;

import com.microsoft.playwright.*;
import com.microsoft.playwright.options.LoadState;
import com.microsoft.playwright.options.SelectOption;

/**
 * Base Page Object with common browser operations.
 *
 * All Page Objects should extend this class.
 */
public abstract class BasePage {

    protected final Page page;

    public BasePage(Page page) {
        this.page = page;
    }

    // ========== Navigation ==========

    /**
     * Navigate to the page's URL.
     * Subclasses should override getPath() to define their URL.
     */
    public void navigate(String baseUrl) {
        page.navigate(baseUrl + getPath());
        page.waitForLoadState(LoadState.NETWORKIDLE);
    }

    /**
     * Get the path for this page (relative to base URL).
     * Example: "/owners/new"
     */
    protected abstract String getPath();

    // ========== Input Operations ==========

    /**
     * Fill an input field (clears existing value first).
     */
    protected void fill(String selector, String value) {
        page.locator(selector).fill(value);
    }

    /**
     * Click an element.
     */
    protected void click(String selector) {
        page.locator(selector).click();
    }

    /**
     * Select an option from a dropdown by value.
     */
    protected void selectOption(String selector, String value) {
        page.locator(selector).selectOption(value);
    }

    /**
     * Select an option from a dropdown by visible text.
     */
    protected void selectOptionByLabel(String selector, String label) {
        page.locator(selector).selectOption(new SelectOption().setLabel(label));
    }

    // ========== Read Operations ==========

    /**
     * Get the text content of an element.
     */
    protected String getText(String selector) {
        return page.locator(selector).textContent();
    }

    /**
     * Get the value of an input field.
     */
    protected String getInputValue(String selector) {
        return page.locator(selector).inputValue();
    }

    /**
     * Get an attribute value.
     */
    protected String getAttribute(String selector, String attribute) {
        return page.locator(selector).getAttribute(attribute);
    }

    /**
     * Get the count of elements matching a selector.
     */
    protected int getCount(String selector) {
        return page.locator(selector).count();
    }

    // ========== State Checks ==========

    /**
     * Check if an element is visible.
     */
    protected boolean isVisible(String selector) {
        return page.locator(selector).isVisible();
    }

    /**
     * Check if an element is enabled.
     */
    protected boolean isEnabled(String selector) {
        return page.locator(selector).isEnabled();
    }

    /**
     * Get the current page URL.
     */
    public String getCurrentUrl() {
        return page.url();
    }

    /**
     * Get the page title.
     */
    public String getTitle() {
        return page.title();
    }

    // ========== Wait Operations ==========

    /**
     * Wait for URL to contain a specific pattern.
     */
    protected void waitForUrl(String urlPattern) {
        page.waitForURL("**" + urlPattern + "**");
    }

    /**
     * Wait for an element to be visible.
     */
    protected void waitForVisible(String selector) {
        page.locator(selector).waitFor(new Locator.WaitForOptions()
                .setState(com.microsoft.playwright.options.WaitForSelectorState.VISIBLE));
    }

    /**
     * Wait for navigation to complete after an action (like a click).
     */
    protected void waitForNavigation(Runnable action) {
        action.run();
        page.waitForURL("**");
    }

    // ========== Screenshot ==========

    /**
     * Take a screenshot of the current page.
     */
    public void screenshot(java.nio.file.Path path) {
        page.screenshot(new Page.ScreenshotOptions()
                .setPath(path)
                .setFullPage(true));
    }
}
