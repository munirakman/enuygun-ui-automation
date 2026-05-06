# enuygun-test-automation

Selenium + JUnit 5 test automation framework for [enuygun.com](https://www.enuygun.com), following the **Page Object Model (POM)** pattern.

---

## Project Structure

```
enuygun-test-automation/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   ├── base/
│   │   │   │   ├── BaseTest.java          # JUnit lifecycle, screenshot on failure
│   │   │   │   └── DriverFactory.java     # WebDriver creation (Chrome / Firefox)
│   │   │   ├── pages/
│   │   │   │   ├── HomePage.java          # Search form interactions
│   │   │   │   └── SearchResultPage.java  # Results, filters, sorting
│   │   │   └── utils/
│   │   │       ├── WaitUtils.java         # All explicit-wait helpers (no Thread.sleep)
│   │   │       ├── ConfigReader.java      # Reads config.properties / system properties
│   │   │       └── ReportUtils.java       # ExtentReports wrapper
│   │   └── resources/
│   │       ├── log4j2.xml                 # Logging configuration
│   │       └── config.properties          # Test parameters
│   └── test/
│       └── java/
│           └── tests/
│               └── EnuygunTest.java       # 3 test cases
├── testData/
│   └── config.properties                  # Editable test parameters
├── logs/                                  # Runtime log files
├── pom.xml
└── README.md
```

---

## Prerequisites

| Tool | Version |
|------|---------|
| Java | 17+ |
| Maven | 3.8+ |
| Chrome / Firefox | latest |

WebDriverManager downloads the matching browser driver automatically — no manual chromedriver/geckodriver setup needed.

---

## Running the Tests

### Default (Chrome)
```bash
mvn test
```

### Firefox
```bash
mvn test -Dbrowser=firefox
```

### Override search parameters at runtime
```bash
mvn test \
  -Dflight.origin=İzmir \
  -Dflight.destination=Antalya \
  -Dflight.departure.date=15-07-2025 \
  -Dflight.return.date=22-07-2025
```

---

## Test Cases

### Case 1 – Basic Flight Search and Time Filter
- Navigates to enuygun.com
- Performs a parameterised round-trip flight search (Istanbul → Ankara)
- Applies a departure-time filter (10:00 – 18:00)
- **Verifies** all displayed flights fall within the specified time range
- **Verifies** the flight list is non-empty and the URL reflects the searched route

### Case 2 – Price Sorting for Turkish Airlines
- Same search as Case 1
- Applies the time filter then selects Turkish Airlines only
- Sorts results by price (ascending)
- **Verifies** every displayed flight belongs to Turkish Airlines
- **Verifies** prices are in ascending order

### Case 3 – Critical Path Testing
End-to-end journey covering the most revenue-critical user flow:

1. Land on homepage
2. Enter round-trip search
3. Verify results load
4. Apply departure-time filter → verify constraint
5. Filter by Turkish Airlines → verify only TK flights shown
6. Sort by price → verify ascending order

---

## Configuration

All parameters live in `src/main/resources/config.properties` (or `testData/config.properties`):

```properties
browser=chrome
flight.origin=İstanbul
flight.destination=Ankara
flight.departure.date=20-06-2025
flight.return.date=27-06-2025
filter.time.start=10
filter.time.end=18
filter.airline=Türk Hava Yolları
```

Any property can be overridden with a `-D` JVM argument.

---

## Reports & Screenshots

- **HTML report**: `reports/TestReport_<timestamp>.html` (ExtentReports Spark)
- **Log file**: `logs/test.log`
- **Screenshots**: `screenshots/<TestName>_<timestamp>.png` (captured automatically on failure)

---

## Design Decisions

| Decision | Rationale |
|----------|-----------|
| `WaitUtils` everywhere | Replaces all `Thread.sleep` calls with `WebDriverWait` / `ExpectedConditions` |
| Page Object Model | Keeps test logic separate from element selectors |
| `ConfigReader` | Centralises configuration; supports runtime overrides |
| `WebDriverManager` | Eliminates manual driver binary management |
| `ExtentReports` | Rich HTML reports with screenshots embedded on failure |
| Cross-browser via `-Dbrowser` | Single property switches between Chrome and Firefox |
