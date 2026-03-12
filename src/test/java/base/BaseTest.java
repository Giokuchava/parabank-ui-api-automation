package base;

import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import utils.ConfigReader;
import utils.DriverManager;
import utils.ScreenshotUtil;

/**
 * Base class for all UI tests.
 * Handles driver setup/teardown and screenshot on failure.
 */
public class BaseTest {

    protected final ConfigReader config = ConfigReader.getInstance();

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        DriverManager.initDriver();
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown(ITestResult result) {
        if (result.getStatus() == ITestResult.FAILURE) {
            ScreenshotUtil.captureAndAttach(
                    DriverManager.getDriver(),
                    "FAILURE - " + result.getName()
            );
        }
        DriverManager.quitDriver();
    }
}