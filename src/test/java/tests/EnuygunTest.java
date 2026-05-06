package tests;

import base.BaseTest;
import org.junit.jupiter.api.*;
import org.openqa.selenium.By;
import pages.HomePage;
import pages.SearchResultPage;
import utils.ConfigReader;
import utils.ReportUtils;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class EnuygunTest extends BaseTest {

    static final String FROM     = ConfigReader.getOrigin();
    static final String TO       = ConfigReader.getDestination();
    static final String DEP      = ConfigReader.getDepartureDate();
    static final String RET      = ConfigReader.getReturnDate();

    // Case 1: Basic flight search
    @Test
    @Order(1)
    @DisplayName("Case 1 - Basic flight search")
    void testFlightSearchAndTimeFilter() {
        HomePage home = new HomePage(driver);
        home.navigate();
        ReportUtils.logInfo("Navigated to enuygun.com");

        SearchResultPage results = home.searchFlight(FROM, TO, DEP, RET);
        results.waitForResults();
        ReportUtils.logInfo("Search completed");

        // Verify 1: Flight list is properly displayed
        assertTrue(driver.findElements(By.xpath("//div[@class='flight-item__wrapper  ']")).size() > 0, "The flight list is not displayed.");
        ReportUtils.logPass("Flight list is displayed");

        // Verify 2: Search results match the selected route
        assertTrue(driver.getCurrentUrl().contains("istanbul"), "Istanbul is not in the URL.");
        assertTrue(driver.getCurrentUrl().contains("ankara"), "Ankara is not in the URL.");
        ReportUtils.logPass("Route matched in URL");

        // Verify 3: All displayed flights have departure times within the specified range (10:00-18:00)
        results.applyTimeFilter();
        List<String> times = results.getDepartureTimes();
        assertFalse(times.isEmpty(), "Kalkış saati listesi boş");
        for (String time : times) {
            int hour = Integer.parseInt(time.split(":")[0]);
            assertTrue(hour >= 10 && hour <= 18, "Saat aralığı dışında uçuş: " + time);
        }
        ReportUtils.logPass("All flights within 10:00-18:00 range");
    }

    // Case 2: Turkish Airlines price ranking
    @Test
    @Order(2)
    @DisplayName("Case 2 - THY Price Ranking of Flights")
    void testPriceSortingTurkishAirlines() {

        SearchResultPage results = new SearchResultPage(driver);
        results.waitForResults();
        ReportUtils.logInfo("Search results");

        results.applyTimeFilter();
        ReportUtils.logInfo("Time filter applied");
        results.selectAirline();
        ReportUtils.logInfo("Airline filter applied");
        results.sortByPrice();
        ReportUtils.logInfo("Price filter applied");

        // Verify 1: Are all flights operated by Turkish Airlines??
        List<String> airlines = results.getAirlines();
        Assertions.assertFalse(airlines.isEmpty(), "The airline list should not be empty.");
        for (String airline : airlines) {
            Assertions.assertTrue(
                    airline.contains("Türk") || airline.contains("Turkish") || airline.contains("TK"),
                    "An airline other than Turkish Airlines has been found.: " + airline
            );
        }
        ReportUtils.logInfo("THY flights verified");

        // Verify 2: Are prices on the rise?
        List<Integer> prices = results.getPrices();
        Assertions.assertFalse(prices.isEmpty(), "The price list should not be empty.");
        for (int i = 1; i < prices.size(); i++) {
            Assertions.assertTrue(
                    prices.get(i) >= prices.get(i - 1),
                    "The price list is out of order.: " + prices.get(i) + " < " + prices.get(i - 1)
            );
        }
        ReportUtils.logInfo("Flights prices verified");
        ReportUtils.logPass("All flights within 10:00-18:00 range and THY flights");
    }

    // Case 3: The critical ones
    @Test
    @Order(3)
    @DisplayName("Case 3 - Critical Path: Search → Filter → Sort")
    void testCriticalPath()  {

        // 1. Has the search results page loaded?
        SearchResultPage results = new SearchResultPage(driver);
        results.waitForResults();
       assertTrue(results.urlContainsRoute("ist", "esb"), "The URL should include the route.");

        // 2. Time filter (10:00 - 18:00)

        List<String> times = results.getDepartureTimes();
        assertFalse(times.isEmpty(), "Flights should not be cancelled after the time filter.");
        for (String time : times) {
            assertTrue(isInRange(time, 10, 18), "There are flights outside of the scheduled time slot.: " + time);
        }

        // 3. Airline filter (THY)
        // results.selectAirline();

        List<String> airlines = results.getAirlines();
        assertFalse(airlines.isEmpty(), "Flights should not be canceled after an airline filter.");
        for (String airline : airlines) {
            assertTrue(
                    airline.contains("Türk") || airline.contains("Turkish") || airline.contains("TK"),
                    "An airline other than Turkish Airlines has been found.: " + airline
            );
        }
    }

    // Range
    private boolean isInRange(String time, int start, int end) {
        try {
            int hour = Integer.parseInt(time.replaceAll("[^0-9:]", "").split(":")[0]);
            return hour >= start && hour <= end;
        } catch (Exception e) {
            return true;
        }
    }
}
