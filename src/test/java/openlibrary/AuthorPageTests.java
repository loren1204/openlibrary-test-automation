package openlibrary;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebElement;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.List;

import static org.openqa.selenium.support.ui.ExpectedConditions.*;

/** Module 7: Author page. */
public class AuthorPageTests extends BaseTest {

    /** Opens Jane Austen's author page through search. */
    private void openJaneAusten() {
        searchFor("Pride and Prejudice Jane Austen");
        // Wait until the author link has loaded, then click it
        WebElement author = wait.until(presenceOfElementLocated(By.cssSelector("li.searchResultItem .bookauthor a")));
        jsClick(author);
        wait.until(urlContains("/authors/"));
        wait.until(visibilityOfElementLocated(By.cssSelector("h1[itemprop='name']")));
    }

    @Test(priority = 31, description = "TC31 - Author page shows the author's name")
    public void TC31_authorName() {
        openJaneAusten();

        Assert.assertTrue(driver.findElement(By.cssSelector("h1[itemprop='name']")).getText().contains("Austen"));
    }

    @Test(priority = 32, description = "TC32 - Browser tab title includes the author's name")
    public void TC32_authorTabTitle() {
        openJaneAusten();

        Assert.assertTrue(driver.getTitle().contains("Jane Austen"), "Tab title was: " + driver.getTitle());
    }

    @Test(priority = 33, description = "TC33 - Author page shows a biography")
    public void TC33_authorBio() {
        openJaneAusten();
        String bio = driver.findElement(By.cssSelector("#contentBody div[itemprop='description']")).getText();

        Assert.assertTrue(bio.length() > 50, "Biography should have text");
    }

    @Test(priority = 34, description = "TC34 - Author page lists the author's works")
    public void TC34_authorWorks() {
        openJaneAusten();
        List<WebElement> works = driver.findElements(By.cssSelector("#searchResults li.searchResultItem h3.booktitle a"));

        Assert.assertTrue(works.size() > 0);
        Assert.assertTrue(works.stream().anyMatch(w -> w.getText().toLowerCase().contains("pride")));
    }

    @Test(priority = 35, description = "TC35 - Searching within the author's works finds 'Emma'")
    public void TC35_searchAuthorWorks() {
        openJaneAusten();
        driver.findElement(By.cssSelector("#works input.searchbox__input")).sendKeys("Emma" + Keys.ENTER);
        wait.until(urlContains("q=Emma"));
        List<WebElement> works = wait.until(presenceOfAllElementsLocatedBy(
                By.cssSelector("#searchResults li.searchResultItem h3.booktitle a")));

        Assert.assertTrue(driver.getCurrentUrl().contains("/authors/"));
        Assert.assertTrue(works.stream().anyMatch(w -> w.getText().toLowerCase().contains("emma")));
    }
}
