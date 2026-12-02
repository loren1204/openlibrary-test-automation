package openlibrary;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebElement;
import org.testng.Assert;
import org.testng.annotations.Test;

import static org.openqa.selenium.support.ui.ExpectedConditions.*;

/** Module 3: Create Account (Sign Up).
 * The form is not submitted: that would create a real account and it is protected by CAPTCHA. */
public class CreateAccountTests extends BaseTest {

    @Test(priority = 11, description = "TC11 - Header 'Sign Up' opens the form with all fields")
    public void TC11_signUpFormLoads() {
        driver.get(BASE_URL);
        driver.findElement(By.cssSelector("ul.auth-component a[href='/account/create']")).click();
        wait.until(visibilityOfElementLocated(By.id("emailAddr")));

        Assert.assertTrue(driver.getCurrentUrl().contains("/account/create"));
        Assert.assertTrue(driver.findElement(By.id("emailAddr")).isDisplayed());
        Assert.assertTrue(driver.findElement(By.id("username")).isDisplayed());
        Assert.assertTrue(driver.findElement(By.id("password")).isDisplayed());
        Assert.assertTrue(driver.findElement(By.id("signup")).isDisplayed());
    }

    @Test(priority = 12, description = "TC12 - Invalid email shows an error")
    public void TC12_invalidEmail() {
        driver.get(BASE_URL + "/account/create");
        wait.until(visibilityOfElementLocated(By.id("emailAddr"))).sendKeys("not-an-email" + Keys.TAB);

        By error = By.id("emailAddrMessage");
        wait.until(d -> !d.findElement(error).getText().isEmpty());
        Assert.assertEquals(driver.findElement(error).getText().trim(), "Must be a valid email address");
    }

    @Test(priority = 13, description = "TC13 - Screen name shorter than 3 characters shows an error")
    public void TC13_shortScreenName() {
        driver.get(BASE_URL + "/account/create");
        wait.until(visibilityOfElementLocated(By.id("username"))).sendKeys("ab" + Keys.TAB);

        By error = By.id("usernameMessage");
        wait.until(d -> !d.findElement(error).getText().isEmpty());
        Assert.assertEquals(driver.findElement(error).getText().trim(), "Must be between 3 and 20 characters");
    }

    @Test(priority = 14, description = "TC14 - Screen name with spaces or symbols shows an error")
    public void TC14_screenNameSymbols() {
        driver.get(BASE_URL + "/account/create");
        wait.until(visibilityOfElementLocated(By.id("username"))).sendKeys("bad name!" + Keys.TAB);

        By error = By.id("usernameMessage");
        wait.until(d -> !d.findElement(error).getText().isEmpty());
        Assert.assertEquals(driver.findElement(error).getText().trim(),
                "Username may only contain numbers, letters, - or _");
    }

    @Test(priority = 15, description = "TC15 - Short password shows an error that clears when fixed")
    public void TC15_passwordLength() {
        driver.get(BASE_URL + "/account/create");
        WebElement password = wait.until(visibilityOfElementLocated(By.id("password")));
        password.sendKeys("ab" + Keys.TAB);

        By error = By.id("passwordMessage");
        wait.until(d -> !d.findElement(error).getText().isEmpty());
        Assert.assertEquals(driver.findElement(error).getText().trim(), "Must be between 3 and 20 characters");

        password.clear();
        password.sendKeys("GoodPass123");
        wait.until(d -> d.findElement(error).getText().isEmpty());
        Assert.assertEquals(driver.findElement(error).getText().trim(), "");
    }
}
