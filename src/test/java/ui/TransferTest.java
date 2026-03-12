package ui;

import base.BaseTest;
import io.qameta.allure.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.AccountOverviewPage;
import pages.LoginPage;
import pages.TransferFundsPage;
import utils.DriverManager;

/**
 * UI Tests for the Transfer Funds feature.
 *
 * KNOWN PARABANK BEHAVIOURS:
 *  - Empty amount → server crashes: "An internal error has occurred"
 *  - Zero  amount → accepted: "Transfer Complete!"
 *  - Transfer page can take 20-30s on the demo server
 */
@Epic("ParaBank UI Tests")
@Feature("Fund Transfer")
public class TransferTest extends BaseTest {

    private static final Logger log = LoggerFactory.getLogger(TransferTest.class);

    @Test(groups = "transfer",
            description = "Successfully transfer funds between two accounts")
    @Story("Happy path transfer")
    @Severity(SeverityLevel.BLOCKER)
    @Description("Logs in, opens Transfer Funds, and transfers $50 between accounts.")
    public void testSuccessfulTransfer() {
        AccountOverviewPage overviewPage = new LoginPage(DriverManager.getDriver())
                .open(config.getBaseUrl())
                .loginAs(config.getDefaultUsername(), config.getDefaultPassword());

        TransferFundsPage transferPage = overviewPage.clickTransferFunds();
        int toIndex = transferPage.getAvailableAccountCount() > 1 ? 1 : 0;

        transferPage.enterAmount("50.00")
                .selectFromAccount(0)
                .selectToAccount(toIndex)
                .clickTransfer();

        Assert.assertTrue(transferPage.isTransferSuccessful(),
                "Transfer Complete header should be displayed.");

        // getSuccessMessage() returns full page panel — assert it contains the amount
        String result = transferPage.getSuccessMessage();
        Assert.assertTrue(result.contains("50"),
                "Result page should mention 50. Actual panel text: [" + result + "]");
    }

    @Test(groups = "transfer",
            description = "Empty amount causes server error - known ParaBank bug")
    @Story("Validation - empty amount (ParaBank bug: server crash)")
    @Severity(SeverityLevel.NORMAL)
    @Description("Submitting with empty amount causes a server-side crash.")
    public void testTransferWithEmptyAmount() {
        AccountOverviewPage overviewPage = new LoginPage(DriverManager.getDriver())
                .open(config.getBaseUrl())
                .loginAs(config.getDefaultUsername(), config.getDefaultPassword());

        TransferFundsPage transferPage = overviewPage.clickTransferFunds();
        transferPage.selectFromAccount(0)
                .selectToAccount(0)
                .clickTransfer();

        Assert.assertTrue(transferPage.isServerErrorDisplayed(),
                "ParaBank should show internal error for empty amount (known bug).");
    }

    @Test(groups = "transfer",
            description = "Zero amount is accepted by ParaBank - known bug")
    @Story("Validation - zero amount (ParaBank bug: accepted)")
    @Severity(SeverityLevel.NORMAL)
    @Description("ParaBank allows $0.00 transfers without validation.")
    public void testTransferWithZeroAmount() {
        AccountOverviewPage overviewPage = new LoginPage(DriverManager.getDriver())
                .open(config.getBaseUrl())
                .loginAs(config.getDefaultUsername(), config.getDefaultPassword());

        TransferFundsPage transferPage = overviewPage.clickTransferFunds();
        transferPage.enterAmount("0")
                .selectFromAccount(0)
                .selectToAccount(0)
                .clickTransfer();

        Assert.assertTrue(transferPage.isTransferSuccessful(),
                "ParaBank accepts $0.00 (known bug). Transfer Complete should appear.");

        // Just verify the success panel is visible and non-empty
        String result = transferPage.getSuccessMessage();
        Assert.assertFalse(result.isEmpty(),
                "Result panel should have text after transfer. Got empty string.");
    }
}