package openlibrary;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.testng.Assert;
import org.testng.annotations.Test;

import static org.openqa.selenium.support.ui.ExpectedConditions.*;

/** Module 1: Home page & site navigation (logo, menu, footer links). */
public class HomeNavigationTests extends BaseTest {

    @Test(priority = 1, description = "TC01 - Home page loads with the Open Library title and logo")
    public void TC01_homePageLoads() {
        driver.get(BASE_URL);
        WebElement logo = wait.until(visibilityOfElementLocated(By.cssSelector(".logo-component img.logo-icon")));

        Assert.assertTrue(driver.getTitle().contains("Open Library"));
        Assert.assertTrue(logo.isDisplayed());
    }

    @Test(priority = 2, description = "TC02 - Clicking the logo returns to the home page")
    public void TC02_logoReturnsHome() {
        driver.get(BASE_URL + "/search?q=Dune");
        driver.findElement(By.cssSelector(".logo-component a[href='/']")).click();
        wait.until(urlMatches("^https?://[^/]+/?$"));

        Assert.assertEquals(driver.getCurrentUrl(), BASE_URL + "/");
    }

    @Test(priority = 3, description = "TC03 - The menu button opens the drawer menu")
    public void TC03_menuOpens() {
        driver.get(BASE_URL);
        By menuButton = By.cssSelector("button.hamburger-trigger");
        wait.until(elementToBeClickable(menuButton)).click();
        wait.until(attributeToBe(menuButton, "aria-expanded", "true"));

        Assert.assertTrue(driver.findElement(By.cssSelector("ul.hamburger-drawer-menu")).isDisplayed());
    }

    @Test(priority = 4, description = "TC04 - Footer 'Subjects' link opens the subjects page")
    public void TC04_footerSubjectsLink() {
        driver.get(BASE_URL);
        WebElement link = driver.findElement(By.cssSelector("footer a[href='/subjects']"));
        jsClick(link);
        wait.until(urlContains("/subjects"));

        Assert.assertTrue(driver.getCurrentUrl().contains("/subjects"));
    }

    @Test(priority = 5, description = "TC05 - Footer 'Help Center' link opens the help page")
    public void TC05_footerHelpLink() {
        driver.get(BASE_URL);
        WebElement link = driver.findElement(By.cssSelector("footer a[href='/help']"));
        jsClick(link);
        wait.until(urlContains("/help"));

        Assert.assertTrue(driver.getCurrentUrl().contains("/help"));
    }
}
