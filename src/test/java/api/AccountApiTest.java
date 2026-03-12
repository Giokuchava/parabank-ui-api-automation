package api;

import base.BaseApiTest;
import io.qameta.allure.*;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

@Epic("ParaBank API Tests")
@Feature("Account API")
public class AccountApiTest extends BaseApiTest {

    private AccountApiClient client;
    private int resolvedAccountId;

    @BeforeClass
    public void setUp() {
        client = new AccountApiClient();
        Response accounts = client.getCustomerAccounts(DEFAULT_CUSTOMER_ID, USERNAME, PASSWORD);
        if (accounts.statusCode() == 200 && !accounts.jsonPath().getList("$").isEmpty()) {
            resolvedAccountId = accounts.jsonPath().getInt("[0].id");
        } else {
            resolvedAccountId = DEFAULT_ACCOUNT_ID;
        }
    }

    @Test(groups = "api", description = "GET /accounts/{id} returns 200 with account details")
    @Story("Get account by ID")
    @Severity(SeverityLevel.BLOCKER)
    public void testGetAccountById() {
        Response response = client.getAccount(resolvedAccountId, USERNAME, PASSWORD);
        Assert.assertEquals(response.statusCode(), 200,
                "Status code should be 200 for valid account.");
        Assert.assertNotNull(response.jsonPath().get("id"),
                "Account ID should be present in response.");
        Assert.assertNotNull(response.jsonPath().get("balance"),
                "Balance field should be present.");
    }

    @Test(groups = "api", description = "GET /customers/{id}/accounts returns account list")
    @Story("Get all accounts for customer")
    @Severity(SeverityLevel.CRITICAL)
    public void testGetCustomerAccounts() {
        Response response = client.getCustomerAccounts(DEFAULT_CUSTOMER_ID, USERNAME, PASSWORD);
        Assert.assertEquals(response.statusCode(), 200, "Status code should be 200.");
        Assert.assertTrue(response.jsonPath().getList("$").size() > 0,
                "Customer should have at least one account.");
    }

    @Test(groups = "api", description = "GET /accounts/{id} returns 401 without authentication")
    @Story("Unauthorized access")
    @Severity(SeverityLevel.CRITICAL)
    public void testGetAccountUnauthorized() {
        Response response = client.getAccount(resolvedAccountId, "invalid", "credentials");
        Assert.assertEquals(response.statusCode(), 401,
                "Should return 401 for invalid credentials.");
    }

    @Test(groups = "api", description = "POST /createAccount creates a new account successfully")
    @Story("Create new account")
    @Severity(SeverityLevel.CRITICAL)
    public void testCreateNewAccount() {
        Response response = client.createAccount(DEFAULT_CUSTOMER_ID, 1, resolvedAccountId,
                USERNAME, PASSWORD);
        Assert.assertEquals(response.statusCode(), 200,
                "Status code should be 200 for account creation.");
        Assert.assertNotNull(response.jsonPath().get("id"),
                "New account should have an ID in the response.");
    }

    @Test(groups = "api", description = "GET /accounts/{id}/transactions returns transaction list")
    @Story("Get account transactions")
    @Severity(SeverityLevel.NORMAL)
    public void testGetAccountTransactions() {
        Response response = client.getAccountTransactions(resolvedAccountId, USERNAME, PASSWORD);
        Assert.assertEquals(response.statusCode(), 200, "Status code should be 200.");
        Assert.assertNotNull(response.jsonPath().getList("$"),
                "Response should be a JSON array.");
    }
}