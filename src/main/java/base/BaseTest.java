package base;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.TestWatcher;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import utils.ReportUtils;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@ExtendWith(BaseTest.ScreenshotOnFailure.class)
public class BaseTest {

    protected static WebDriver driver;
    protected static final Logger log = LogManager.getLogger(BaseTest.class);

    @BeforeAll
    static void setup() {
        driver = DriverFactory.getDriver();
        ReportUtils.initReport();
    }

    @AfterAll
    static void teardown() {
        ReportUtils.flushReport();
        DriverFactory.quit();
    }

    protected static String takeScreenshot(String testName) {
        try {
            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
            String fileName = testName.replaceAll("\\s+", "_") + "_" + timestamp + ".png";
            Path screenshotsDir = Paths.get("screenshots");
            Files.createDirectories(screenshotsDir);
            File src = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
            Path dest = screenshotsDir.resolve(fileName);
            Files.copy(src.toPath(), dest);
            log.info("Screenshot saved: {}", dest.toAbsolutePath());
            return dest.toAbsolutePath().toString();
        } catch (IOException e) {
            log.error("Failed to save screenshot: {}", e.getMessage());
            return null;
        }
    }

    static class ScreenshotOnFailure implements TestWatcher {
        @Override
        public void testFailed(ExtensionContext context, Throwable cause) {
            String testName = context.getDisplayName();
            log.error("Test failed: {}", testName);
            takeScreenshot(testName);
        }
    }
}