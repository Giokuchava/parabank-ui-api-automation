package api;

import io.restassured.response.Response;

/**
 * API client for ParaBank Account endpoints.
 *
 * Endpoints covered:
 *  GET  /accounts/{accountId}
 *  GET  /customers/{customerId}/accounts
 *  POST /createAccount?customerId=&newAccountType=&fromAccountId=
 *  GET  /accounts/{accountId}/transactions
 */
public class AccountApiClient extends ApiClient {

    /**
     * Retrieve a single account by ID.
     */
    public Response getAccount(int accountId, String username, String password) {
        return get("/accounts/" + accountId, username, password);
    }

    /**
     * Retrieve all accounts for a customer.
     */
    public Response getCustomerAccounts(int customerId, String username, String password) {
        return get("/customers/" + customerId + "/accounts", username, password);
    }

    /**
     * Create a new account.
     *
     * @param newAccountType 0 = CHECKING, 1 = SAVINGS
     */
    public Response createAccount(int customerId, int newAccountType, int fromAccountId,
                                  String username, String password) {
        return postWithParams("/createAccount", username, password,
                "customerId", customerId,
                "newAccountType", newAccountType,
                "fromAccountId", fromAccountId);
    }

    /**
     * Retrieve transactions for an account.
     */
    public Response getAccountTransactions(int accountId, String username, String password) {
        return get("/accounts/" + accountId + "/transactions", username, password);
    }
}