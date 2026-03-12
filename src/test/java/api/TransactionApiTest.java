package api;

import base.BaseApiTest;
import io.qameta.allure.*;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

/**
 * API Tests for ParaBank Transaction endpoints.
 */
@Epic("ParaBank API Tests")
@Feature("Transaction API")
public class TransactionApiTest extends BaseApiTest {

    private TransactionApiClient transactionClient;
    private AccountApiClient accountClient;
    private int resolvedAccountId;
    private int secondAccountId;

    @BeforeClass
    public void setUp() {
        transactionClient = new TransactionApiClient();
        accountClient = new AccountApiClient();

        // Resolve real account IDs dynamically
        Response accounts = accountClient.getCustomerAccounts(DEFAULT_CUSTOMER_ID, USERNAME, PASSWORD);
        if (accounts.statusCode() == 200 && accounts.jsonPath().getList("$").size() >= 2) {
            resolvedAccountId = accounts.jsonPath().getInt("[0].id");
            secondAccountId   = accounts.jsonPath().getInt("[1].id");
        } else {
            resolvedAccountId = DEFAULT_ACCOUNT_ID;
            secondAccountId   = DEFAULT_ACCOUNT_ID + 1;
        }
    }

    @Test(groups = "api",
            description = "POST /transfer successfully transfers funds between accounts")
    @Story("Transfer funds via API")
    @Severity(SeverityLevel.BLOCKER)
    public void testTransferFunds() {
        Response response = transactionClient.transferFunds(
                resolvedAccountId, secondAccountId, 10.00, USERNAME, PASSWORD);

        Assert.assertEquals(response.statusCode(), 200,
                "Status code should be 200 for successful transfer.");
    }

    @Test(groups = "api",
            description = "POST /transfer returns error for negative amount")
    @Story("Transfer validation - negative amount")
    @Severity(SeverityLevel.CRITICAL)
    public void testTransferNegativeAmount() {
        Response response = transactionClient.transferFunds(
                resolvedAccountId, secondAccountId, -10.00, USERNAME, PASSWORD);

        // ParaBank should reject negative transfers with 4xx
        Assert.assertTrue(response.statusCode() >= 400,
                "Negative transfer amount should result in a 4xx status code.");
    }

    @Test(groups = "api",
            description = "GET transactions by date range returns valid results")
    @Story("Find transactions by date range")
    @Severity(SeverityLevel.NORMAL)
    public void testGetTransactionsByDateRange() {
        // First make a transfer so we have a transaction
        transactionClient.transferFunds(resolvedAccountId, secondAccountId, 5.00, USERNAME, PASSWORD);

        Response response = transactionClient.getTransactionsByDateRange(
                resolvedAccountId, "01-01-2024", "12-31-2025", USERNAME, PASSWORD);

        Assert.assertEquals(response.statusCode(), 200,
                "Status code should be 200 for date range query.");
    }

    @Test(groups = "api",
            description = "GET transactions by amount returns matching transactions")
    @Story("Find transactions by amount")
    @Severity(SeverityLevel.NORMAL)
    public void testGetTransactionsByAmount() {
        // Make a transfer of a specific amount
        transactionClient.transferFunds(resolvedAccountId, secondAccountId, 42.00, USERNAME, PASSWORD);

        Response response = transactionClient.getTransactionsByAmount(
                resolvedAccountId, 42.00, USERNAME, PASSWORD);

        Assert.assertEquals(response.statusCode(), 200,
                "Status code should be 200 when querying by amount.");
    }

    @Test(groups = "api",
            description = "POST /transfer returns 401 without authentication")
    @Story("Unauthorized transfer")
    @Severity(SeverityLevel.CRITICAL)
    public void testTransferUnauthorized() {
        Response response = transactionClient.transferFunds(
                resolvedAccountId, secondAccountId, 10.00, "baduser", "badpass");

        Assert.assertEquals(response.statusCode(), 401,
                "Should return 401 for unauthenticated transfer request.");
    }
}