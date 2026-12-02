package openlibrary;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;
import org.testng.Assert;
import org.testng.SkipException;
import org.testng.annotations.Test;

import java.util.ArrayList;
import java.util.List;

import static org.openqa.selenium.support.ui.ExpectedConditions.*;

/** Module 8: Borrow (Checkout).
 * On Open Library, "checkout" is called Borrow: e-books are lent through the Internet Archive. */
public class BorrowTests extends BaseTest {

    /**
     * Finds an e-book with a Borrow button and opens its page.
     * Tries current reads first; new releases often can't be borrowed, so it falls back to general searches.
     */
    private void openBorrowableBook() {
        String[] searches = {"Alchemised", "Sunrise on the Reaping", "history", "science", "cooking", "biography"};
        By borrowButton = By.cssSelector("a.cta-btn--borrow");
        for (String s : searches) {
            driver.get(BASE_URL + "/search?q=" + s.replace(" ", "+") + "&mode=ebooks");
            recoverIfBlocked();
            // Wait for the page to finish loading (works even when there are 0 results)
            wait.until(d -> "complete".equals(((JavascriptExecutor) d).executeScript("return document.readyState")));

            // Results that show a Borrow button (at most 3 per search, to keep requests low)
            List<String> links = new ArrayList<>();
            for (WebElement result : driver.findElements(By.cssSelector("li.searchResultItem"))) {
                if (links.size() < 3 && !result.findElements(borrowButton).isEmpty()) {
                    links.add(result.findElement(By.cssSelector("h3.booktitle a")).getAttribute("href"));
                }
            }
            // The search list can show Borrow for an edition the book page doesn't, so check the page itself
            for (String link : links) {
                driver.get(link);
                wait.until(visibilityOfElementLocated(BOOK_TITLE));
                if (driver.findElements(borrowButton).stream().anyMatch(WebElement::isDisplayed)) {
                    System.out.println(">>> Borrowable book: " + driver.findElement(BOOK_TITLE).getText());
                    return;
                }
            }
        }
        throw new SkipException("No borrowable book found");
    }

    @Test(priority = 36, description = "TC36 - A lendable e-book shows a Borrow button")
    public void TC36_borrowButtonShown() {
        openBorrowableBook();

        Assert.assertTrue(firstVisible(By.cssSelector("a.cta-btn--borrow")).isDisplayed());
    }

    @Test(priority = 37, description = "TC37 - Borrow button says it lends from the Internet Archive")
    public void TC37_borrowButtonTooltip() {
        openBorrowableBook();
        String tooltip = firstVisible(By.cssSelector("a.cta-btn--borrow")).getAttribute("title");

        Assert.assertEquals(tooltip, "Borrow ebook from Internet Archive");
    }

    @Test(priority = 38, description = "TC38 - The Loans page requires logging in")
    public void TC38_loansNeedLogin() {
        driver.get(BASE_URL + "/account/loans");
        wait.until(urlContains("/account/login"));

        Assert.assertTrue(driver.getCurrentUrl().contains("/account/login"));
    }

    @Test(priority = 39, description = "TC39 - Clicking Borrow while logged out asks you to log in")
    public void TC39_borrowNeedsLogin() {
        openBorrowableBook();
        firstVisible(By.cssSelector("a.cta-btn--borrow")).click();
        wait.until(or(
                urlContains("login"),
                visibilityOfElementLocated(By.cssSelector("form[name='login'], ol-otp-login"))));

        Assert.assertTrue(driver.findElements(By.cssSelector("form[name='hamburger-logout']")).isEmpty(),
                "User should still be logged out");
    }

    @Test(priority = 40, description = "TC40 - Logged-in user can borrow a book and return it")
    public void TC40_borrowAndReturn() {
        if (EMAIL.isEmpty()) throw new SkipException("Set OL_EMAIL and OL_PASSWORD in the run configuration");
        logIn();
        try {
            borrowAndReturn();
        } finally {
            logOut();
        }
    }

    private void borrowAndReturn() {
        openBorrowableBook();
        String title = driver.findElement(BOOK_TITLE).getText().trim();
        String bookUrl = driver.getCurrentUrl();

        // Borrow
        firstVisible(By.cssSelector("a.cta-btn--borrow")).click();
        wait.until(not(urlToBe(bookUrl)));

        // Check it is in Loans
        driver.get(BASE_URL + "/account/loans");
        List<WebElement> loans = wait.until(presenceOfAllElementsLocatedBy(By.cssSelector("a.borrowResults")));
        Assert.assertTrue(loans.stream().anyMatch(l -> l.getText().contains(title)), title + " should be in Loans");

        // Return it (submit that row's return form directly to skip the "Really return?" pop-up)
        WebElement returnForm = null;
        for (WebElement row : driver.findElements(By.cssSelector(".borrow-table tbody tr"))) {
            if (row.getText().contains(title)) {
                returnForm = row.findElement(By.cssSelector("form.return-form"));
                break;
            }
        }
        Assert.assertNotNull(returnForm, "Could not find the Return button for " + title);
        ((JavascriptExecutor) driver).executeScript("arguments[0].submit();", returnForm);
        // Wait for the form submit to actually reload the page (the URL check alone passes instantly)
        wait.until(stalenessOf(returnForm));
        driver.get(BASE_URL + "/account/loans");
        wait.until(d -> "complete".equals(((JavascriptExecutor) d).executeScript("return document.readyState")));
        Assert.assertTrue(driver.findElements(By.cssSelector("a.borrowResults")).stream()
                .noneMatch(l -> l.getText().contains(title)), title + " should be returned");
    }
}
