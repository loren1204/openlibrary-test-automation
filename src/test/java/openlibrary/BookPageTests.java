package openlibrary;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.List;

import static org.openqa.selenium.support.ui.ExpectedConditions.*;

/** Module 6: Book page.
 * Uses two books that exist (The Handmaid's Tale, Alchemised) and one that doesn't. */
public class BookPageTests extends BaseTest {

    /**
     * Opens a book page through search.
     * The first result is not always the right book, so it picks the result with that title.
     */
    private void openBook(String search, String titleKeyword) {
        searchFor(search);
        List<WebElement> titles = wait.until(presenceOfAllElementsLocatedBy(
                By.cssSelector("li.searchResultItem h3.booktitle a")));

        WebElement book = titles.stream()
                .filter(t -> t.getText().toLowerCase().contains(titleKeyword))
                .findFirst()
                .orElse(titles.get(0));

        jsClick(book);
        wait.until(visibilityOfElementLocated(BOOK_TITLE));
    }

    /** Opens The Handmaid's Tale by Margaret Atwood. */
    private void openHandmaidsTale() {
        openBook("The Handmaid's Tale Margaret Atwood", "handmaid");
    }

    /** Opens Alchemised by SenLinYu. */
    private void openAlchemised() {
        openBook("Alchemised SenLinYu", "alchemised");
    }

    @Test(priority = 26, description = "TC26 - Book page shows the title and author")
    public void TC26_titleAndAuthor() {
        openHandmaidsTale();

        String title = driver.findElement(BOOK_TITLE).getText();
        Assert.assertTrue(title.toLowerCase().contains("handmaid"), "Title was: " + title);
        Assert.assertTrue(driver.findElement(BOOK_AUTHOR).getText().contains("Atwood"));
    }

    @Test(priority = 27, description = "TC27 - A new release shows its title and author")
    public void TC27_newReleaseTitleAndAuthor() {
        openAlchemised();

        String title = driver.findElement(BOOK_TITLE).getText();
        Assert.assertTrue(title.toLowerCase().contains("alchemised"), "Title was: " + title);
        Assert.assertTrue(driver.findElement(BOOK_AUTHOR).getText().toLowerCase().contains("senlinyu"));
    }

    @Test(priority = 28, description = "TC28 - A book that doesn't exist shows a not-found page")
    public void TC28_bookNotFound() {
        // Made-up book ID that no book has
        driver.get(BASE_URL + "/works/OL0000000000W");
        recoverIfBlocked();
        wait.until(d -> "complete".equals(((JavascriptExecutor) d).executeScript("return document.readyState")));

        Assert.assertTrue(driver.findElements(BOOK_TITLE).isEmpty(), "No book title should be shown");
        String page = (driver.getTitle() + " " + driver.findElement(By.tagName("body")).getText()).toLowerCase();
        Assert.assertTrue(page.contains("not found") || page.contains("404"), "Tab title was: " + driver.getTitle());
    }

    @Test(priority = 29, description = "TC29 - Clicking the author opens the author page")
    public void TC29_authorLink() {
        openHandmaidsTale();
        jsClick(driver.findElement(BOOK_AUTHOR));
        wait.until(urlContains("/authors/"));
        WebElement name = wait.until(visibilityOfElementLocated(By.cssSelector("h1[itemprop='name']")));

        Assert.assertTrue(name.getText().contains("Atwood"));
    }

    @Test(priority = 30, description = "TC30 - Browser tab title includes the book title")
    public void TC30_tabTitle() {
        openAlchemised();

        Assert.assertTrue(driver.getTitle().toLowerCase().contains("alchemised"), "Tab title was: " + driver.getTitle());
    }
}
