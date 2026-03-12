package ui;

import base.BaseTest;
import io.qameta.allure.*;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.RegisterPage;
import utils.DriverManager;
import utils.ScreenshotUtil;
import utils.TestDataGenerator;

/**
 * UI Tests for the ParaBank Registration flow.
 */
@Epic("ParaBank UI Tests")
@Feature("User Registration")
public class RegistrationTest extends BaseTest {

    @Test(groups = "registration",
            description = "Successfully register a new user with valid data")
    @Story("Happy path registration")
    @Severity(SeverityLevel.BLOCKER)
    public void testSuccessfulRegistration() {
        String username = TestDataGenerator.getUsername();
        String password = TestDataGenerator.getPassword();

        // Log exact values so we can see them in the console
        System.out.println("=== REGISTRATION TEST DATA ===");
        System.out.println("Username : " + username);
        System.out.println("Password : " + password);
        System.out.println("==============================");

        RegisterPage registerPage = new RegisterPage(DriverManager.getDriver())
                .open(config.getBaseUrl())
                .fillPersonalInfo(
                        TestDataGenerator.getFirstName(),
                        TestDataGenerator.getLastName(),
                        TestDataGenerator.getAddress(),
                        TestDataGenerator.getCity(),
                        TestDataGenerator.getState(),
                        TestDataGenerator.getZipCode(),
                        TestDataGenerator.getPhone(),
                        TestDataGenerator.getSsn()
                )
                .fillCredentials(username, password, password)
                .clickRegister();

        // Always take a screenshot at the moment of assertion — pass or fail
      //  ScreenshotUtil.captureAndAttach(DriverManager.getDriver(), "After_Register_Click");

        // Log current URL and page source snippet for debugging
        String currentUrl = DriverManager.getDriver().getCurrentUrl();
        String pageText   = DriverManager.getDriver().findElement(
                org.openqa.selenium.By.tagName("body")).getText();
        System.out.println("=== POST-REGISTER STATE ===");
        System.out.println("URL        : " + currentUrl);
        System.out.println("Page text  : " + pageText.substring(0, Math.min(pageText.length(), 800)));
        System.out.println("===========================");

        Assert.assertTrue(registerPage.isRegistrationSuccessful(),
                "Welcome header not found. URL=[" + currentUrl + "] PageText=[" +
                        pageText.substring(0, Math.min(pageText.length(), 300)) + "]");
    }

    @Test(groups = "registration",
            description = "Registration fails when all fields are empty")
    @Story("Validation - empty fields")
    @Severity(SeverityLevel.CRITICAL)
    public void testRegistrationWithEmptyFields() {
        RegisterPage registerPage = new RegisterPage(DriverManager.getDriver())
                .open(config.getBaseUrl())
                .clickRegister();

        Assert.assertTrue(registerPage.hasAnyValidationError(),
                "At least one validation error should be shown when all fields are empty.");
    }

    @Test(groups = "registration",
            description = "Registration fails when passwords do not match")
    @Story("Validation - password mismatch")
    @Severity(SeverityLevel.NORMAL)
    public void testRegistrationWithMismatchedPasswords() {
        RegisterPage registerPage = new RegisterPage(DriverManager.getDriver())
                .open(config.getBaseUrl())
                .fillPersonalInfo(
                        TestDataGenerator.getFirstName(),
                        TestDataGenerator.getLastName(),
                        TestDataGenerator.getAddress(),
                        TestDataGenerator.getCity(),
                        TestDataGenerator.getState(),
                        TestDataGenerator.getZipCode(),
                        TestDataGenerator.getPhone(),
                        TestDataGenerator.getSsn()
                )
                .fillCredentials(
                        TestDataGenerator.getUsername(),
                        "Password1111",
                        "DifferentPassword2222"
                )
                .clickRegister();

        boolean stayedOnRegPage = !registerPage.isRegistrationSuccessful();
        boolean showedError     = registerPage.hasPasswordMismatchError();

        Assert.assertTrue(stayedOnRegPage,
                "Registration should NOT succeed when passwords do not match.");
        Assert.assertTrue(showedError,
                "A password mismatch validation error should be displayed.");
    }

    @Test(groups = "registration",
            description = "Registration fails with a duplicate username")
    @Story("Validation - duplicate username")
    @Severity(SeverityLevel.NORMAL)
    public void testRegistrationWithDuplicateUsername() {
        RegisterPage registerPage = new RegisterPage(DriverManager.getDriver())
                .open(config.getBaseUrl())
                .fillPersonalInfo(
                        TestDataGenerator.getFirstName(),
                        TestDataGenerator.getLastName(),
                        TestDataGenerator.getAddress(),
                        TestDataGenerator.getCity(),
                        TestDataGenerator.getState(),
                        TestDataGenerator.getZipCode(),
                        TestDataGenerator.getPhone(),
                        TestDataGenerator.getSsn()
                )
                // "john" is the pre-seeded demo user — always exists
                .fillCredentials("john", "demo", "demo")
                .clickRegister();

        Assert.assertFalse(registerPage.isRegistrationSuccessful(),
                "Registration should fail with a duplicate username.");
        Assert.assertTrue(registerPage.hasAnyValidationError(),
                "A duplicate username error should be displayed.");
    }
}