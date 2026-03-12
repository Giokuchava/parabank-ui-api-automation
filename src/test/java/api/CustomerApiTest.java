package api;

import base.BaseApiTest;
import io.qameta.allure.*;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

/**
 * API Tests for ParaBank Customer endpoints.
 */
@Epic("ParaBank API Tests")
@Feature("Customer API")
public class CustomerApiTest extends BaseApiTest {

    private CustomerApiClient client;

    @BeforeClass
    public void setUp() {
        client = new CustomerApiClient();
    }

    @Test(groups = "api",
            description = "GET /customers/{id} returns 200 with customer details")
    @Story("Get customer profile")
    @Severity(SeverityLevel.BLOCKER)
    public void testGetCustomer() {
        Response response = client.getCustomer(DEFAULT_CUSTOMER_ID, USERNAME, PASSWORD);

        Assert.assertEquals(response.statusCode(), 200,
                "Status code should be 200 for a valid customer ID.");
        Assert.assertNotNull(response.jsonPath().get("id"),
                "Customer ID should be present.");
        Assert.assertNotNull(response.jsonPath().get("firstName"),
                "First name should be present.");
        Assert.assertNotNull(response.jsonPath().get("lastName"),
                "Last name should be present.");
    }

    @Test(groups = "api",
            description = "GET /customers/{id} returns 401 for unauthenticated request")
    @Story("Unauthorized customer access")
    @Severity(SeverityLevel.CRITICAL)
    public void testGetCustomerUnauthorized() {
        Response response = client.getCustomer(DEFAULT_CUSTOMER_ID, "bad_user", "bad_pass");

        Assert.assertEquals(response.statusCode(), 401,
                "Should return 401 for unauthenticated request.");
    }

    @Test(groups = "api",
            description = "GET /customers/{id} returns 404 for non-existent customer")
    @Story("Customer not found")
    @Severity(SeverityLevel.NORMAL)
    public void testGetNonExistentCustomer() {
        Response response = client.getCustomer(99999999, USERNAME, PASSWORD);

        // ParaBank may return 404 or 500 for unknown IDs
        int status = response.statusCode();
        Assert.assertTrue(status == 404 || status == 500,
                "Should return 404 or 500 for non-existent customer ID.");
    }

    @Test(groups = "api",
            description = "Customer response contains valid address fields")
    @Story("Customer profile fields validation")
    @Severity(SeverityLevel.NORMAL)
    public void testCustomerResponseHasAddressFields() {
        Response response = client.getCustomer(DEFAULT_CUSTOMER_ID, USERNAME, PASSWORD);
        Assert.assertEquals(response.statusCode(), 200);

        // Validate address structure
        Assert.assertNotNull(response.jsonPath().get("address"),
                "Address object should be present.");
        Assert.assertNotNull(response.jsonPath().get("address.street"),
                "Street should be present in address.");
        Assert.assertNotNull(response.jsonPath().get("address.city"),
                "City should be present in address.");
    }
}