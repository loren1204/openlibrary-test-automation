package openlibrary;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;
import org.testng.Assert;
import org.testng.SkipException;
import org.testng.annotations.Test;

import static org.openqa.selenium.support.ui.ExpectedConditions.*;

/** Module 2: Login. */
public class LoginTests extends BaseTest {

    @Test(priority = 6, description = "TC06 - Header 'Log In' opens the login page")
    public void TC06_loginPageLoads() {
        driver.get(BASE_URL);
        driver.findElement(By.cssSelector("ul.auth-component a[href='/account/login']")).click();
        WebElement heading = wait.until(visibilityOfElementLocated(By.cssSelector("h1.ol-signup-hero__title")));

        Assert.assertTrue(driver.getCurrentUrl().contains("/account/login"));
        Assert.assertEquals(heading.getText().trim(), "Log In");
        Assert.assertTrue(driver.findElement(By.linkText("Forgot your Password?")).isDisplayed());
    }

    @Test(priority = 7, description = "TC07 - Empty login form cannot be submitted")
    public void TC07_emptyLoginBlocked() {
        driver.get(BASE_URL + "/account/login");
        driver.findElement(By.cssSelector("button[name='login']")).click();

        WebElement email = driver.findElement(By.id("username"));
        Boolean missing = (Boolean) ((JavascriptExecutor) driver)
                .executeScript("return arguments[0].validity.valueMissing;", email);
        Assert.assertTrue(missing, "Email should be marked as required");
        Assert.assertTrue(driver.getCurrentUrl().contains("/account/login"));
    }

    @Test(priority = 8, description = "TC08 - Wrong email/password shows an error message")
    public void TC08_wrongPasswordShowsError() {
        // Same login steps as a real account (handles the human check), with a made-up email
        submitLogin("qa.nobody." + System.currentTimeMillis() + "@example.com", "WrongPassword123");

        WebElement error = firstVisible(LOGIN_ERROR);
        System.out.println("Error shown: " + error.getText());
        Assert.assertTrue(error.isDisplayed());
    }

    @Test(priority = 9, description = "TC09 - The eye icon shows and hides the password")
    public void TC09_passwordToggle() {
        driver.get(BASE_URL + "/account/login");
        WebElement password = driver.findElement(By.id("password"));
        WebElement eyeIcon = driver.findElement(By.cssSelector("form[name='login'] .password-visibility-toggle"));
        password.sendKeys("Secret123");

        Assert.assertEquals(password.getAttribute("type"), "password");
        eyeIcon.click();
        Assert.assertEquals(password.getAttribute("type"), "text");
        eyeIcon.click();
        Assert.assertEquals(password.getAttribute("type"), "password");
    }

    @Test(priority = 10, description = "TC10 - A real account can log in and log out")
    public void TC10_loginAndLogout() {
        if (EMAIL.isEmpty()) throw new SkipException("Set OL_EMAIL and OL_PASSWORD in the run configuration");
        logIn();
        try {
            Assert.assertFalse(driver.findElements(By.cssSelector("form[name='hamburger-logout']")).isEmpty(),
                    "Account menu should appear after logging in");
        } finally {
            // Always log out, so a failure here can't leave the later modules logged in
            logOut();
        }
        Assert.assertTrue(driver.findElements(By.cssSelector("form[name='hamburger-logout']")).isEmpty());
    }
}
