package e2e.base;

import com.microsoft.playwright.*;
import org.junit.jupiter.api.*;

import java.io.FileInputStream;
import java.io.IOException;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Properties;

/**
 * Base class for all E2E tests.
 * Manages Playwright lifecycle and login session.
 *
 * Usage: extend this class in your test classes.
 *
 * Template variables:
 *   - No variables needed, configure via e2e-config.properties
 */
public abstract class BaseE2ETest {

    // Shared across all tests in the session
    protected static Playwright playwright;
    protected static Browser browser;
    protected static Properties config;

    // Per-test instance
    protected BrowserContext context;
    protected Page page;

    // Paths
    private static final Path CONFIG_PATH = Path.of("src/test/resources/e2e/e2e-config.properties");
    private static final Path AUTH_FILE = Path.of("src/test/resources/e2e/auth/auth.json");
    private static final Path REPORTS_DIR = Path.of("src/test/resources/e2e/reports");

    // Current run
    protected static Path currentRunDir;
    protected static Path screenshotDir;

    @BeforeAll
    static void globalSetup() throws IOException {
        // Load configuration
        config = new Properties();
        if (Files.exists(CONFIG_PATH)) {
            try (FileInputStream fis = new FileInputStream(CONFIG_PATH.toFile())) {
                config.load(fis);
            }
        }

        // Initialize Playwright
        playwright = Playwright.create();
        browser = playwright.chromium().launch(new BrowserType.LaunchOptions()
                .setHeadless(Boolean.parseBoolean(config.getProperty("e2e.headless", "true"))));

        // Create run directory
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        currentRunDir = REPORTS_DIR.resolve("run_" + timestamp);
        screenshotDir = currentRunDir.resolve("screenshots");
        Files.createDirectories(screenshotDir);

        // Handle login
        boolean loginRequired = Boolean.parseBoolean(config.getProperty("e2e.login.required", "false"));
        if (loginRequired) {
            ensureLoggedIn();
        }
    }

    @AfterAll
    static void globalTeardown() {
        if (browser != null) {
            browser.close();
        }
        if (playwright != null) {
            playwright.close();
        }
    }

    @BeforeEach
    void setUp() {
        boolean loginRequired = Boolean.parseBoolean(config.getProperty("e2e.login.required", "false"));

        if (loginRequired && Files.exists(AUTH_FILE)) {
            // Reuse saved login session
            context = browser.newContext(new Browser.NewContextOptions()
                    .setStorageStatePath(AUTH_FILE));
        } else {
            context = browser.newContext();
        }

        page = context.newPage();
    }

    @AfterEach
    void tearDown(TestInfo testInfo) {
        if (page != null) {
            // Auto-screenshot on test completion
            String testName = testInfo.getDisplayName().replaceAll("[^a-zA-Z0-9_]", "_");
            try {
                page.screenshot(new Page.ScreenshotOptions()
                        .setPath(screenshotDir.resolve(testName + ".png"))
                        .setFullPage(true));
            } catch (Exception e) {
                // Ignore screenshot errors
            }
            page.close();
        }
        if (context != null) {
            context.close();
        }
    }

    // ========== Helper Methods ==========

    /**
     * Get the base URL from configuration.
     */
    protected String getBaseUrl() {
        return config.getProperty("e2e.base-url", "http://localhost:8080");
    }

    /**
     * Navigate to a path relative to the base URL.
     */
    protected void navigateTo(String path) {
        page.navigate(getBaseUrl() + path);
    }

    /**
     * Take a named screenshot.
     */
    protected void screenshot(String name) {
        page.screenshot(new Page.ScreenshotOptions()
                .setPath(screenshotDir.resolve(name + ".png"))
                .setFullPage(true));
    }

    /**
     * Perform login and save session state.
     * Override this method if your login page differs from the default.
     */
    private static void ensureLoggedIn() throws IOException {
        if (Files.exists(AUTH_FILE)) {
            return; // Already have a valid session
        }

        String loginUrl = config.getProperty("e2e.login.url", "/login");
        String username = config.getProperty("e2e.login.username", "");
        String password = config.getProperty("e2e.login.password", "");
        String baseUrl = config.getProperty("e2e.base-url", "http://localhost:8080");

        // Username selector - common patterns
        String usernameSelector = config.getProperty("e2e.login.username-selector", "#username");
        String passwordSelector = config.getProperty("e2e.login.password-selector", "#password");
        String submitSelector = config.getProperty("e2e.login.submit-selector", "button[type='submit']");

        BrowserContext loginContext = browser.newContext();
        Page loginPage = loginContext.newPage();

        loginPage.navigate(baseUrl + loginUrl);
        loginPage.fill(usernameSelector, username);
        loginPage.fill(passwordSelector, password);
        loginPage.click(submitSelector);
        loginPage.waitForLoadState();

        // Save session state
        Files.createDirectories(AUTH_FILE.getParent());
        loginContext.storageState(new BrowserContext.StorageStateOptions().setPath(AUTH_FILE));

        loginPage.close();
        loginContext.close();
    }
}
