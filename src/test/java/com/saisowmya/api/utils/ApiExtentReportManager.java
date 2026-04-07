package com.saisowmya.api.utils;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;
import com.saisowmya.api.config.ApiConfig;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * ApiExtentReportManager — HTML report manager for API test suite.
 *
 * Author: Sai Sowmya Bhogavilli
 */
public class ApiExtentReportManager {

    private static final Logger log = LogManager.getLogger(ApiExtentReportManager.class);
    private static ExtentReports extent;
    private static final ThreadLocal<ExtentTest> testThread = new ThreadLocal<>();

    private ApiExtentReportManager() {}

    public static synchronized void initReports() {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss"));
        String reportPath = ApiConfig.getInstance().getReportPath() + "API_Report_" + timestamp + ".html";

        ExtentSparkReporter spark = new ExtentSparkReporter(reportPath);
        spark.config().setTheme(Theme.DARK);
        spark.config().setDocumentTitle("API Automation Report — Sai Sowmya Bhogavilli");
        spark.config().setReportName("RestAssured + TestNG API Test Suite");

        extent = new ExtentReports();
        extent.attachReporter(spark);
        extent.setSystemInfo("Author",    "Sai Sowmya Bhogavilli");
        extent.setSystemInfo("Framework", "RestAssured + TestNG");
        extent.setSystemInfo("Target API","https://reqres.in");
        extent.setSystemInfo("Java",      System.getProperty("java.version"));

        log.info("API ExtentReport initialised at: {}", reportPath);
    }

    public static ExtentTest createTest(String testName, String category) {
        ExtentTest test = extent.createTest(testName).assignCategory(category);
        testThread.set(test);
        return test;
    }

    public static void setCurrentTest(ExtentTest test) {
        testThread.set(test);
    }

    public static ExtentTest getCurrentTest() {
        return testThread.get();
    }

    public static synchronized void flushReports() {
        if (extent != null) {
            extent.flush();
            log.info("API ExtentReport flushed.");
        }
    }
}
