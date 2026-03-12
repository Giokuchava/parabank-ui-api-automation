package ui;

import base.BaseTest;
import io.qameta.allure.*;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.AccountOverviewPage;
import pages.LoginPage;
import pages.OpenNewAccountPage;
import utils.DriverManager;

/**
 * UI Tests for account management (overview & open new account).
 */
@Epic("ParaBank UI Tests")
@Feature("Account Management")
public class AccountTest extends BaseTest {

    @Test(groups = "account",
            description = "Account overview shows at least one account after login")
    @Story("View accounts overview")
    @Severity(SeverityLevel.CRITICAL)
    public void testAccountOverviewShowsAccounts() {
        AccountOverviewPage overviewPage = new LoginPage(DriverManager.getDriver())
                .open(config.getBaseUrl())
                .loginAs(config.getDefaultUsername(), config.getDefaultPassword());

        Assert.assertTrue(overviewPage.getAccountCount() > 0,
                "At least one account should be visible in the overview.");
    }

    @Test(groups = "account",
            description = "User can open a new SAVINGS account")
    @Story("Open new savings account")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Logs in, navigates to Open New Account, selects SAVINGS type, and verifies success.")
    public void testOpenNewSavingsAccount() {
        AccountOverviewPage overviewPage = new LoginPage(DriverManager.getDriver())
                .open(config.getBaseUrl())
                .loginAs(config.getDefaultUsername(), config.getDefaultPassword());

        OpenNewAccountPage openPage = overviewPage.clickOpenNewAccount();
        openPage.selectAccountType("SAVINGS")
                .selectFirstFromAccount()
                .clickOpenAccount();

        Assert.assertTrue(openPage.isAccountOpenedSuccessfully(),
                "New SAVINGS account should be opened successfully.");
        Assert.assertFalse(openPage.getNewAccountId().isEmpty(),
                "New account ID should not be empty.");
    }

    @Test(groups = "account",
            description = "User can open a new CHECKING account")
    @Story("Open new checking account")
    @Severity(SeverityLevel.NORMAL)
    public void testOpenNewCheckingAccount() {
        AccountOverviewPage overviewPage = new LoginPage(DriverManager.getDriver())
                .open(config.getBaseUrl())
                .loginAs(config.getDefaultUsername(), config.getDefaultPassword());

        OpenNewAccountPage openPage = overviewPage.clickOpenNewAccount();
        openPage.selectAccountType("CHECKING")
                .selectFirstFromAccount()
                .clickOpenAccount();

        Assert.assertTrue(openPage.isAccountOpenedSuccessfully(),
                "New CHECKING account should be opened successfully.");
    }

    @Test(groups = "account",
            description = "Clicking an account navigates to its activity page")
    @Story("View account activity")
    @Severity(SeverityLevel.NORMAL)
    public void testViewAccountActivity() {
        AccountOverviewPage overviewPage = new LoginPage(DriverManager.getDriver())
                .open(config.getBaseUrl())
                .loginAs(config.getDefaultUsername(), config.getDefaultPassword());

        String accountNumber = overviewPage.getFirstAccountNumber();
        Assert.assertFalse(accountNumber.isEmpty(), "Account number should not be empty.");

        var activityPage = overviewPage.clickAccount(accountNumber);
        Assert.assertFalse(activityPage.getBalance().isEmpty(),
                "Balance should be displayed on activity page.");
    }
}