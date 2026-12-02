# Automated Testing of OpenLibrary.org

Selenium WebDriver + TestNG + Maven test suite for [OpenLibrary.org](https://openlibrary.org).
Final project for CEN 4072 Software Testing (Fall 2026), Florida Gulf Coast University.

**Team:** Daniel Waterman, Lorenna Solis Rivera

## What it tests

40 automated UI tests across 8 modules (5 tests each), run as one integrated TestNG suite:

| Module | Test class | Tests |
|---|---|---|
| 1. Home & Navigation | `HomeNavigationTests` | TC01–TC05 |
| 2. Login | `LoginTests` | TC06–TC10 |
| 3. Create Account | `CreateAccountTests` | TC11–TC15 |
| 4. Search | `SearchTests` | TC16–TC20 |
| 5. Subjects | `SubjectTests` | TC21–TC25 |
| 6. Book Page | `BookPageTests` | TC26–TC30 |
| 7. Author Page | `AuthorPageTests` | TC31–TC35 |
| 8. Borrow (Checkout) | `BorrowTests` | TC36–TC40 |

Final recorded run: **40 passed, 0 failed, 0 skipped** (20 min 17 sec).

## Tools

Java 27 · Selenium WebDriver 4.41.0 · TestNG 7.12.0 · Maven · WebDriverManager 6.3.3 · IntelliJ IDEA · Microsoft Edge

## Running the suite

1. Open the folder in IntelliJ and load it as a Maven project.
2. Run `testng.xml` (all 40 tests) or `testng-account.xml` (only TC10 and TC40).
3. When Edge opens, complete Open Library's "verify you are human" check by hand if it appears. The suite waits for it and never bypasses it.

### Environment variables (Run → Edit Configurations)

| Variable | Purpose | Default |
|---|---|---|
| `OL_EMAIL`, `OL_PASSWORD` | Verified Open Library test account for TC10 and TC40. Without them, those two tests are skipped. | blank |
| `OL_PAUSE_SECONDS` | Pause before each test, so the site doesn't rate-limit the run | 4 |
| `OL_MODULE_BREAK_SECONDS` | Break between modules | 0 |

The final run used `OL_PAUSE_SECONDS=15` and `OL_MODULE_BREAK_SECONDS=60`. No credentials are stored in the code.

## Live-site constraints handled

- **Bot protection:** the suite waits for a person to complete the human check (never bypassed) and refills the login form if the site clears it.
- **Rate limiting:** configurable pacing, plus an automatic wait-and-reload (30, 60, then 90 seconds) on Open Library's "Hmm..." page.
- **Pop-up banners:** the donation banner covering links and the Log In button is handled with scrolling and click retries.
- **Dynamic content:** explicit waits instead of fixed sleeps; tests target the visible copy of duplicated elements.
