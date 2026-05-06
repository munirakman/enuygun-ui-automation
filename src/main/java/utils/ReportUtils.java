package utils;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.Status;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class ReportUtils {

    private static final Logger log = LogManager.getLogger(ReportUtils.class);
    private static ExtentReports extent;
    private static final ThreadLocal<ExtentTest> testThread = new ThreadLocal<>();

    public static void initReport() {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        String reportPath = Paths.get("reports", "TestReport_" + timestamp + ".html")
                .toAbsolutePath().toString();

        ExtentSparkReporter spark = new ExtentSparkReporter(reportPath);
        spark.config().setTheme(Theme.STANDARD);
        spark.config().setDocumentTitle("Enuygun Test Automation Report");
        spark.config().setReportName("Flight Search & Filter Tests");

        extent = new ExtentReports();
        extent.attachReporter(spark);
        extent.setSystemInfo("Application", "enuygun.com");
        extent.setSystemInfo("Browser", System.getProperty("browser", "chrome"));
        extent.setSystemInfo("Environment", "Production");

        log.info("Extent report initialised at: {}", reportPath);
    }

    public static ExtentTest startTest(String testName, String description) {
        ExtentTest test = extent.createTest(testName, description);
        testThread.set(test);
        log.info("Test started: {}", testName);
        return test;
    }


    public static void logPass(String message) {
        if (testThread.get() != null) {
            testThread.get().log(Status.PASS, message);
        }
        log.info("[PASS] {}", message);
    }

    public static void logInfo(String message) {
        if (testThread.get() != null) {
            testThread.get().log(Status.INFO, message);
        }
        log.info("[INFO] {}", message);
    }

    public static void flushReport() {
        if (extent != null) {
            extent.flush();
            log.info("Extent report flushed.");
        }
        testThread.remove();
    }
}
