package com.saisowmya.api.tests;

import com.saisowmya.api.config.SpecFactory;
import com.saisowmya.api.utils.ApiExtentReportManager;
import com.aventstack.extentreports.ExtentTest;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.ITestResult;
import org.testng.annotations.*;

/**
 * BaseApiTest — parent for all API test classes.
 * Handles RestAssured global config, report lifecycle, and per-test logging.
 *
 * Author: Sai Sowmya Bhogavilli
 */
public class BaseApiTest {

    protected final Logger log = LogManager.getLogger(getClass());

    @BeforeSuite(alwaysRun = true)
    public void globalSetup() {
        SpecFactory.configureRestAssured();
        ApiExtentReportManager.initReports();
        log.info("=== API Test Suite Started ===");
    }

    @AfterSuite(alwaysRun = true)
    public void globalTearDown() {
        ApiExtentReportManager.flushReports();
        log.info("=== API Test Suite Finished ===");
    }

    @BeforeMethod(alwaysRun = true)
    public void beforeEachTest(java.lang.reflect.Method method) {
        log.info("---- Starting API test: {} ----", method.getName());
        ExtentTest test = ApiExtentReportManager.createTest(
                method.getName(),
                method.getDeclaringClass().getSimpleName()
        );
        ApiExtentReportManager.setCurrentTest(test);
    }

    @AfterMethod(alwaysRun = true)
    public void afterEachTest(ITestResult result) {
        String name = result.getMethod().getMethodName();
        switch (result.getStatus()) {
            case ITestResult.FAILURE -> {
                log.error("FAILED: {}", name);
                ApiExtentReportManager.getCurrentTest()
                        .fail("FAILED")
                        .fail(result.getThrowable());
            }
            case ITestResult.SKIP -> {
                log.warn("SKIPPED: {}", name);
                ApiExtentReportManager.getCurrentTest().skip("SKIPPED");
            }
            default -> {
                log.info("PASSED: {}", name);
                ApiExtentReportManager.getCurrentTest().pass("PASSED");
            }
        }
    }
}
