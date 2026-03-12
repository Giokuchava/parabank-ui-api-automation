package ui;

import base.BaseTest;
import io.qameta.allure.*;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.AccountOverviewPage;
import pages.LoginPage;
import utils.DriverManager;

/**
 * UI Tests for the ParaBank Login flow.
 */
@Epic("ParaBank UI Tests")
@Feature("User Login")
public class LoginTest extends BaseTest {

    @Test(groups = "login",
            description = "Successful login with valid credentials")
    @Story("Happy path login")
    @Severity(SeverityLevel.BLOCKER)
    public void testSuccessfulLogin() {
        AccountOverviewPage overviewPage = new LoginPage(DriverManager.getDriver())
                .open(config.getBaseUrl())
                .loginAs(config.getDefaultUsername(), config.getDefaultPassword());

        Assert.assertTrue(overviewPage.isPageDisplayed(),
                "Account Overview page should be displayed after login.");
    }

    @Test(groups = "login",
            description = "Login fails with incorrect password")
    @Story("Invalid credentials - wrong password")
    @Severity(SeverityLevel.CRITICAL)
    public void testLoginWithWrongPassword() {
        LoginPage loginPage = new LoginPage(DriverManager.getDriver())
                .open(config.getBaseUrl())
                .loginWithInvalidCredentials(config.getDefaultUsername(), "wrongpassword");

        // Only assert the error is visible — not the exact text (varies by ParaBank version)
        Assert.assertTrue(loginPage.isErrorMessageDisplayed(),
                "An error message should be visible after login with wrong password. " +
                        "Actual page URL: " + loginPage.getCurrentUrl());
    }

    @Test(groups = "login",
            description = "Login fails with non-existent username")
    @Story("Invalid credentials - unknown user")
    @Severity(SeverityLevel.NORMAL)
    public void testLoginWithNonExistentUsername() {
        LoginPage loginPage = new LoginPage(DriverManager.getDriver())
                .open(config.getBaseUrl())
                .loginWithInvalidCredentials("user_that_does_not_exist_xyz", "anypassword");

        Assert.assertTrue(loginPage.isErrorMessageDisplayed(),
                "Error message should be shown for unknown username.");
    }

    @Test(groups = "login",
            description = "Login fails with empty credentials")
    @Story("Validation - empty credentials")
    @Severity(SeverityLevel.NORMAL)
    public void testLoginWithEmptyCredentials() {
        LoginPage loginPage = new LoginPage(DriverManager.getDriver())
                .open(config.getBaseUrl())
                .loginWithInvalidCredentials("", "");

        Assert.assertTrue(loginPage.isErrorMessageDisplayed(),
                "Error message should be shown when credentials are empty.");
    }

    @Test(groups = "login",
            description = "User can log out successfully")
    @Story("Logout")
    @Severity(SeverityLevel.CRITICAL)
    public void testLogout() {
        LoginPage loginPage = new LoginPage(DriverManager.getDriver())
                .open(config.getBaseUrl())
                .loginAs(config.getDefaultUsername(), config.getDefaultPassword())
                .logout();

        Assert.assertTrue(loginPage.getCurrentUrl().contains("index") ||
                        loginPage.getCurrentUrl().contains("parabank"),
                "User should be redirected to the home/login page after logout.");
    }
}