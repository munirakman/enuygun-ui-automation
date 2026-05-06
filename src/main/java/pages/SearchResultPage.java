package pages;

import org.openqa.selenium.*;
import org.openqa.selenium.interactions.Actions;
import utils.WaitUtils;

import java.util.ArrayList;
import java.util.List;

public class SearchResultPage {

    WebDriver driver;
    WaitUtils wait;

    By flights       = By.xpath("//div[@class='flight-item__wrapper  ']");
    By sortPriceBtn  = By.xpath("//div[@data-testid='sortButtons0']");
    By airlinesCard  = By.xpath("(//span[@class='card-title'])[6]");
    By turkishAirlines = By.xpath("//span[@class='search__filter_airlines-TK --span-3']");
    By timeFilterCard = By.xpath("(//i[@class='ei-timer'])[1]");
    By sliderOne = By.xpath("(//div[@class='rc-slider-handle rc-slider-handle-1'])[1]");
    By sliderTwo = By.xpath("(//div[@class='rc-slider-handle rc-slider-handle-2'])[1]");
    By allAirlines = By.xpath("//div[@class='summary-marketing-airlines ']");
    By allPrices = By.xpath("//span[@class='money-int']");

    public SearchResultPage(WebDriver driver) {
        this.driver = driver;
        wait = new WaitUtils(driver);
    }

    public void waitForResults() {

        List<String> tabs = new ArrayList<>(driver.getWindowHandles());

        if (tabs.size() > 1) {
            driver.switchTo().window(tabs.get(tabs.size() - 1));
        }
        wait.waitForPageLoad();
        wait.waitForVisibility(flights);
    }


    public List<String> getDepartureTimes() {
        By allTimes = By.xpath("//div[@data-testid='departureTime']");
        wait.waitForVisibility(allTimes);
        List<WebElement> elements = driver.findElements(allTimes);
        List<String> times = new ArrayList<>();
        for (WebElement el : elements) {
            times.add(el.getText().trim());
        }
        return times;
    }

    public List<String> getAirlines() {
        wait.waitForVisibility(allAirlines);
        List<WebElement> elements = driver.findElements(allAirlines);
        List<String> names = new ArrayList<>();
        for (WebElement el : elements) {
            names.add(el.getText().trim());
        }
        return names;
    }

    public List<Integer> getPrices() {

        wait.waitForVisibility(allPrices);
        List<WebElement> elements = driver.findElements(allPrices);
        List<Integer> prices = new ArrayList<>();
        for (WebElement el : elements) {
            try {
                String raw = el.getText().replaceAll("[^0-9]", "");
                if (!raw.isEmpty()) prices.add(Integer.parseInt(raw));
            } catch (Exception ignored) {}
        }
        return prices;
    }

    public void applyTimeFilter() {
        JavascriptExecutor js = (JavascriptExecutor) driver;
        js.executeScript("window.scrollBy(0, 500)");

        wait.waitForClickability(timeFilterCard);
        driver.findElement(timeFilterCard).click();

        Actions actions = new Actions(driver);

        // Sol topu 10:00'a çek
        WebElement solTop = wait.waitForVisibility(sliderOne);
        actions.clickAndHold(solTop)
                .moveByOffset(100, 0)
                .release()
                .perform();

        // Sağ topu JS ile mouse event göndererek çek
        WebElement sagTop = wait.waitForVisibility(sliderTwo);
        js.executeScript(
                "var el = arguments[0];" +
                        "var rect = el.getBoundingClientRect();" +
                        "var x = rect.left + rect.width/2;" +
                        "var y = rect.top + rect.height/2;" +
                        "el.dispatchEvent(new MouseEvent('mousedown', {bubbles:true, clientX:x, clientY:y}));" +
                        "el.dispatchEvent(new MouseEvent('mousemove', {bubbles:true, clientX:x-60, clientY:y}));" +
                        "el.dispatchEvent(new MouseEvent('mouseup',   {bubbles:true, clientX:x-60, clientY:y}));",
                sagTop
        );

        wait.waitForPageLoad();

        wait.waitForClickability(timeFilterCard);
        driver.findElement(timeFilterCard).click();

    }

    public void selectAirline() {
        wait.waitForClickability(airlinesCard);

        JavascriptExecutor js = (JavascriptExecutor) driver;
        js.executeScript("window.scrollBy(0, 500)");

        wait.waitForClickability(airlinesCard);
        driver.findElement(airlinesCard).click();
        wait.waitForClickability(turkishAirlines).click();
        wait.waitForPageLoad();
    }

    public void sortByPrice() {
        wait.waitForVisibility(sortPriceBtn).click();
        waitForResults();
    }

    public boolean urlContainsRoute(String from, String to) {
        String url = driver.getCurrentUrl().toLowerCase();
        return url.contains(from.toLowerCase()) && url.contains(to.toLowerCase());
    }
}
