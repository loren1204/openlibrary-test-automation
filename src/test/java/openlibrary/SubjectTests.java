package openlibrary;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebElement;
import org.testng.Assert;
import org.testng.annotations.Test;

import static org.openqa.selenium.support.ui.ExpectedConditions.*;

/** Module 5: Subjects (browse books by subject). */
public class SubjectTests extends BaseTest {

    @Test(priority = 21, description = "TC21 - Subject page shows the subject name")
    public void TC21_subjectName() {
        driver.get(BASE_URL + "/subjects/fantasy");
        WebElement heading = wait.until(visibilityOfElementLocated(By.cssSelector(".page-heading-search-box h1")));

        Assert.assertEquals(heading.getText().trim().toLowerCase(), "fantasy");
    }

    @Test(priority = 22, description = "TC22 - Subject page shows how many works it has")
    public void TC22_subjectWorkCount() {
        driver.get(BASE_URL + "/subjects/fantasy");
        String countText = wait.until(visibilityOfElementLocated(By.cssSelector("#coversCount a"))).getText();
        long count = Long.parseLong(countText.replaceAll("[^0-9]", ""));
        System.out.println("Fantasy works: " + count);

        Assert.assertTrue(count > 100);
    }

    @Test(priority = 23, description = "TC23 - The works count link opens a search with results")
    public void TC23_seeAllWorks() {
        driver.get(BASE_URL + "/subjects/science_fiction");
        wait.until(elementToBeClickable(By.cssSelector("#coversCount a"))).click();
        wait.until(urlContains("/search"));
        wait.until(presenceOfElementLocated(By.cssSelector("li.searchResultItem")));

        Assert.assertTrue(driver.findElements(By.cssSelector("li.searchResultItem")).size() > 0);
    }

    @Test(priority = 24, description = "TC24 - Searching from a subject page stays in that subject")
    public void TC24_searchWithinSubject() {
        driver.get(BASE_URL + "/subjects/fantasy");
        wait.until(visibilityOfElementLocated(By.cssSelector("form.pagesearchbox input.searchbox__input")))
                .sendKeys("dragon" + Keys.ENTER);
        wait.until(urlContains("/search"));
        wait.until(presenceOfElementLocated(By.cssSelector("li.searchResultItem")));

        Assert.assertTrue(driver.getCurrentUrl().contains("subject_facet"));
        Assert.assertTrue(driver.findElements(By.cssSelector("li.searchResultItem")).size() > 0);
    }

    @Test(priority = 25, description = "TC25 - A subject that doesn't exist shows a message")
    public void TC25_unknownSubject() {
        driver.get(BASE_URL + "/subjects/zzqxjv_not_a_real_subject");
        WebElement message = wait.until(visibilityOfElementLocated(By.cssSelector(".page-heading-search-box p")));

        Assert.assertTrue(message.getText().contains("couldn't find any books"));
    }
}
