package pages;

import org.openqa.selenium.*;
import utils.WaitUtils;

public class HomePage {

    WebDriver driver;
    WaitUtils wait;

    By originInput      = By.xpath("//label[@data-testid='flight-origin-input-comp']");
    By destInput        = By.xpath("//label[@data-testid='flight-destination-input-comp']");
    By firstSuggestion  = By.xpath("//button[@data-testid='flight-search-popular-item-origin-0']");
    By secondSuggestion = By.xpath("//button[@data-testid='flight-search-popular-item-destination-1']");
    By departureDateBtn = By.xpath("//input[@data-testid='enuygun-homepage-flight-departureDate-datepicker-input']");
    By returnDateBtn    = By.xpath("//input[@data-testid='enuygun-homepage-flight-returnDate-datepicker-input']");
    By searchBtn        = By.xpath("//button[@data-testid='enuygun-homepage-flight-submitButton']");
    By cookieBtn        = By.id("onetrust-accept-btn-handler");
    By roundTripTab     = By.xpath("//div[@data-testid='search-round-trip-text']");
    By checkbox = By.xpath("//span[@data-testid='flight-oneWayCheckbox-checked-span']");

    public HomePage(WebDriver driver) {
        this.driver = driver;
        wait = new WaitUtils(driver);
    }

    public void navigate() {
        driver.get("https://www.enuygun.com");
        wait.waitForPageLoad();
        dismissCookie();
    }

    public void dismissCookie() {
        try { wait.waitForClickability(cookieBtn).click();
        wait.waitForPageLoad();} catch (Exception ignored) {}
    }

   public void selectRoundTrip() {
        try { wait.waitForClickability(roundTripTab).click();
        } catch (Exception ignored) {}
    }


    public void setOrigin(String city) {
        WebElement el = wait.waitForClickability(originInput);
        el.click();
        el.sendKeys(city);
        pickFirstSuggestion();
    }

    public void setDestination(String city) {
        WebElement el = wait.waitForClickability(destInput);
        el.click();
        el.sendKeys(city);
        pickSecondSuggestion();
    }

    private void pickFirstSuggestion() {
        try { wait.waitForClickability(firstSuggestion).click(); } catch (Exception ignored) {}
    }

    private void pickSecondSuggestion() {
        try { wait.waitForClickability(secondSuggestion).click();
            wait.waitForClickability(checkbox).click();} catch (Exception ignored) {}
    }

    public void setDepartureDate(String ddMMyyy) {
        wait.waitForClickability(departureDateBtn).click();
        pickDate(ddMMyyy);
    }

    public void setReturnDate(String ddMMyyy) {
        try { wait.waitForClickability(returnDateBtn).click(); } catch (Exception ignored) {}
        pickDate(ddMMyyy);
    }

    private void pickDate(String ddMMyyy) {
        String[] p   = ddMMyyy.split("-");
        String day   = String.valueOf(Integer.parseInt(p[0]));
        String iso   = p[2] + "-" + p[1] + "-" + String.format("%02d", Integer.parseInt(p[0]));
        By dayLocator = By.xpath(
            "//*[@data-date='" + iso + "']" +
            "|//td[@data-day='" + day + "'][not(contains(@class,'disabled'))]" +
            "|//button[normalize-space()='" + day + "' and not(@disabled)]");
        for (int i = 0; i < 12; i++) {
            try { wait.waitForClickability(dayLocator).click(); return; }
            catch (Exception e) { clickNextMonth(); }
        }
    }

    private void clickNextMonth() {
        By next = By.xpath(
            "//button[contains(@aria-label,'next') or contains(@aria-label,'ileri') or contains(@class,'next')]" +
            "|//*[@data-testid='calendar-next']");
        try { driver.findElement(next).click(); } catch (Exception ignored) {}
    }

    public SearchResultPage clickSearch() {
        wait.waitForClickability(searchBtn).click();
        return new SearchResultPage(driver);
    }

    public SearchResultPage searchFlight(String from, String to, String depDate, String retDate) {
        selectRoundTrip();
        setOrigin(from);
        setDestination(to);
        setDepartureDate(depDate);
        setReturnDate(retDate);
        return clickSearch();
    }
}
