package openlibrary;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.List;

import static org.openqa.selenium.support.ui.ExpectedConditions.*;

/** Module 4: Search. */
public class SearchTests extends BaseTest {

    @Test(priority = 16, description = "TC16 - Searching a title returns matching books")
    public void TC16_searchByTitle() {
        searchFor("The Hobbit");
        List<WebElement> titles = driver.findElements(By.cssSelector("li.searchResultItem h3.booktitle a"));

        Assert.assertTrue(titles.size() > 0, "Expected results");
        Assert.assertTrue(titles.get(0).getText().toLowerCase().contains("hobbit"));
    }

    @Test(priority = 17, description = "TC17 - Searching an author returns books by that author")
    public void TC17_searchByAuthor() {
        searchFor("Tolkien");
        List<WebElement> authors = driver.findElements(By.cssSelector("li.searchResultItem .bookauthor a"));

        boolean found = authors.stream().anyMatch(a -> a.getText().contains("Tolkien"));
        Assert.assertTrue(found, "An author should be Tolkien");
    }

    @Test(priority = 18, description = "TC18 - The search box keeps the searched text")
    public void TC18_searchBoxKeepsText() {
        searchFor("Moby Dick");
        String boxText = driver.findElement(By.cssSelector("input.searchbox__input")).getAttribute("value");

        Assert.assertEquals(boxText, "Moby Dick");
        Assert.assertTrue(driver.getCurrentUrl().contains("q=Moby"));
    }

    @Test(priority = 19, description = "TC19 - Nonsense text returns no results")
    public void TC19_noResults() {
        searchFor("zzqxjvkw qwpzrt 98765");

        Assert.assertEquals(driver.findElements(By.cssSelector("li.searchResultItem")).size(), 0);
    }

    @Test(priority = 20, description = "TC20 - Clicking a result opens the book page")
    public void TC20_resultOpensBook() {
        searchFor("The Hobbit");
        jsClick(driver.findElement(By.cssSelector("li.searchResultItem h3.booktitle a")));
        WebElement title = wait.until(visibilityOfElementLocated(BOOK_TITLE));

        Assert.assertTrue(driver.getCurrentUrl().contains("/works/") || driver.getCurrentUrl().contains("/books/"));
        Assert.assertTrue(title.getText().toLowerCase().contains("hobbit"));
    }
}
