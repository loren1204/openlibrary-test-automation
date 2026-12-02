package openlibrary;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.By;
import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.SkipException;
import org.testng.annotations.AfterSuite;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.BeforeSuite;

import java.time.Duration;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

import static org.openqa.selenium.support.ui.ExpectedConditions.*;

/**
 * Project: OpenLibrary.org - CEN 4072 Software Testing Final Project
 *
 * Shared setup for all 8 test classes (8 modules x 5 tests = 40 test cases).
 *
 * Automation constraint - bot protection: Open Library may show a
 * "verify you are human" check. It is NOT bypassed. Instead ONE browser is
 * opened for the whole suite (@BeforeSuite) and the tester completes the check
 * by hand once; every test class then reuses that same browser session.
 */
public class BaseTest {

    protected static final String BASE_URL = "https://openlibrary.org";

    // Browser to run the tests in: "edge" or "chrome" (that browser must be installed)
    protected static final String BROWSER = "edge";

    // Book pages draw the title twice (a hidden mobile copy and the desktop copy),
    // so these point at the visible desktop copy.
    protected static final By BOOK_TITLE = By.cssSelector(".work-title-and-author.desktop h1.work-title");
    protected static final By BOOK_AUTHOR = By.cssSelector(".work-title-and-author.desktop h2.edition-byline a");

    // Test account for TC10 and TC40, read from the OL_EMAIL / OL_PASSWORD environment
    // variables in the run configuration (blank = those two tests are skipped)
    protected static final String EMAIL = System.getenv().getOrDefault("OL_EMAIL", "");
    protected static final String PASSWORD = System.getenv().getOrDefault("OL_PASSWORD", "");

    // Kept in a field so Java doesn't discard the logging setting below
    static final Logger SELENIUM_LOG = Logger.getLogger("org.openqa.selenium");

    // Pacing so Open Library isn't hit too fast (it blocks rapid requests).
    // Slow it down without changing code: set OL_PAUSE_SECONDS / OL_MODULE_BREAK_SECONDS in the run configuration.
    protected static final int PAUSE_BETWEEN_TESTS_SECONDS = envInt("OL_PAUSE_SECONDS", 4);
    protected static final int BREAK_BETWEEN_MODULES_SECONDS = envInt("OL_MODULE_BREAK_SECONDS", 0);
    private static boolean firstModule = true;

    protected static WebDriver driver;
    protected static WebDriverWait wait;

    @BeforeSuite
    public void setUp() {
        // Hide Selenium's harmless "Unable to find CDP implementation" warnings
        SELENIUM_LOG.setLevel(Level.SEVERE);

        if (BROWSER.equals("chrome")) {
            WebDriverManager.chromedriver().setup();
            driver = new ChromeDriver();
        } else {
            WebDriverManager.edgedriver().setup();
            driver = new EdgeDriver();
        }
        driver.manage().window().maximize();

        driver.get(BASE_URL);
        System.out.println(">>> If Open Library asks you to verify you are human, complete it in the browser window now.");
        new WebDriverWait(driver, Duration.ofMinutes(2))
                .until(visibilityOfElementLocated(By.cssSelector(".logo-component img.logo-icon")));
        System.out.println(">>> Open Library loaded. Starting tests.");

        wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    @AfterSuite(alwaysRun = true)
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }

    /** Runs before each module (test class): takes a longer break, except before the first one. */
    @BeforeClass(alwaysRun = true)
    public void breakBetweenModules() {
        if (!firstModule && BREAK_BETWEEN_MODULES_SECONDS > 0) {
            System.out.println(">>> Taking a " + BREAK_BETWEEN_MODULES_SECONDS + "s break before " + getClass().getSimpleName());
            sleepSeconds(BREAK_BETWEEN_MODULES_SECONDS);
        }
        firstModule = false;
    }

    /** Runs before each test: slows the suite down and waits out the site's "Hmm..." page. */
    @BeforeMethod(alwaysRun = true)
    public void paceRequests() {
        sleepSeconds(PAUSE_BETWEEN_TESTS_SECONDS);
        // Never fail here: a failure in this step would make TestNG skip every test after it
        try {
            recoverIfBlocked();
        } catch (Exception e) {
            System.out.println(">>> Open Library didn't respond before this test: " + e.getClass().getSimpleName());
        }
    }

    // ---------- Shared helper methods ----------

    /** If Open Library shows its "Hmm..." page (too many requests), waits and reloads instead of failing. */
    protected void recoverIfBlocked() {
        for (int attempt = 1; attempt <= 3 && driver.getTitle().startsWith("Hmm"); attempt++) {
            System.out.println(">>> Open Library is rate-limiting us. Waiting " + (attempt * 30) + "s and retrying (" + attempt + "/3)...");
            sleepSeconds(attempt * 30);
            driver.navigate().refresh();
            wait.until(d -> "complete".equals(((JavascriptExecutor) d).executeScript("return document.readyState")));
        }
    }

    /** Reads a whole number from an environment variable, or uses the default if it isn't set. */
    private static int envInt(String name, int defaultValue) {
        try {
            return Integer.parseInt(System.getenv().getOrDefault(name, String.valueOf(defaultValue)).trim());
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    /** Pauses the test for the given number of seconds. */
    protected static void sleepSeconds(int seconds) {
        try {
            Thread.sleep(seconds * 1000L);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    /** Types a search into the search page and waits for the results (handles dynamic loading). */
    protected void searchFor(String text) {
        driver.get(BASE_URL + "/search");
        recoverIfBlocked();
        wait.until(visibilityOfElementLocated(By.cssSelector("input.searchbox__input")))
                .sendKeys(text + Keys.ENTER);
        wait.until(urlContains("q="));
        // Wait for the results page to finish loading (works even when there are 0 results)
        wait.until(d -> "complete".equals(((JavascriptExecutor) d).executeScript("return document.readyState")));
        recoverIfBlocked();
    }

    /** Waits for and returns the first element matching the locator that is actually visible. */
    protected WebElement firstVisible(By locator) {
        return wait.until(d -> d.findElements(locator).stream()
                .filter(WebElement::isDisplayed).findFirst().orElse(null));
    }

    // Error message the login page shows for a wrong email/password
    protected static final By LOGIN_ERROR = By.cssSelector(".flash-messages .error");

    /** Logs in with the test account (see submitLogin for how the human check is handled). */
    protected void logIn() {
        submitLogin(EMAIL, PASSWORD);
        if (driver.getCurrentUrl().contains("/account/login")) {
            throw new AssertionError("Login failed: " + driver.findElement(LOGIN_ERROR).getText());
        }
        System.out.println(">>> Logged in.");
    }

    /**
     * Submits the login form, and returns once the page leaves the login form or shows a login error.
     * A "verify you are human" check is NOT bypassed: the test waits (up to 3 minutes) for the
     * tester to complete it. The site can then return to an empty form, so it is refilled (max 3 tries).
     */
    protected void submitLogin(String email, String password) {
        driver.get(BASE_URL + "/account/login");
        System.out.println(">>> Logging in. If a human check or donation banner appears, handle it in the browser.");

        long deadline = System.currentTimeMillis() + Duration.ofMinutes(3).toMillis();
        int attempts = 0;
        while (driver.getCurrentUrl().contains("/account/login")
                && driver.findElements(LOGIN_ERROR).stream().noneMatch(WebElement::isDisplayed)) {
            if (System.currentTimeMillis() > deadline) {
                if (driver.getCurrentUrl().contains("/verify_human")) {
                    // The site's bot protection would not let the automated browser through.
                    // That is a limit of the live site, not a defect, so the test is skipped with the reason.
                    throw new SkipException("Blocked by Open Library's human verification in the automated browser "
                            + "- run this test case manually");
                }
                throw new AssertionError("Still on the login page after 3 minutes (" + attempts + " login attempts)");
            }
            List<WebElement> emailBoxes = driver.findElements(By.id("username"));
            boolean formIsEmpty = !emailBoxes.isEmpty() && emailBoxes.get(0).isDisplayed()
                    && emailBoxes.get(0).getAttribute("value").isEmpty();
            if (formIsEmpty && attempts < 3) {
                attempts++;
                System.out.println(">>> Filling in the login form (attempt " + attempts + ")");
                emailBoxes.get(0).sendKeys(email);
                driver.findElement(By.id("password")).sendKeys(password);
                clickLoginButton();
            }
            sleepSeconds(2);
        }
    }

    /** Clicks Log In; if the donation banner or human check covers it, retries for up to 2 minutes. */
    private void clickLoginButton() {
        WebElement loginButton = driver.findElement(By.cssSelector("button[name='login']"));
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", loginButton);
        new WebDriverWait(driver, Duration.ofMinutes(2))
                .ignoring(ElementClickInterceptedException.class)
                .until(d -> {
                    loginButton.click();
                    return true;
                });
    }

    /** Logs out (uses the same logout form as the site's menu). */
    protected void logOut() {
        if (!driver.findElements(By.cssSelector("form[name='hamburger-logout']")).isEmpty()) {
            ((JavascriptExecutor) driver).executeScript("document.forms['hamburger-logout'].submit();");
            wait.until(presenceOfElementLocated(By.cssSelector("ul.auth-component a[href='/account/login']")));
        }
    }

    /** Clicks with JavaScript, for links that a pop-up banner may be covering. */
    protected void jsClick(WebElement element) {
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].scrollIntoView({block: 'center'}); arguments[0].click();", element);
    }
}
