package api;

import io.restassured.response.Response;

/**
 * API client for ParaBank Transaction endpoints.
 *
 * Endpoints covered:
 *  GET  /transactions/{transactionId}
 *  POST /transfer?fromAccountId=&toAccountId=&amount=
 *  GET  /accounts/{accountId}/transactions/amount/{amount}
 *  GET  /accounts/{accountId}/transactions/fromDate/{fromDate}/toDate/{toDate}
 */
public class TransactionApiClient extends ApiClient {

    /**
     * Get a transaction by ID.
     */
    public Response getTransaction(int transactionId, String username, String password) {
        return get("/transactions/" + transactionId, username, password);
    }

    /**
     * Transfer funds between accounts.
     */
    public Response transferFunds(int fromAccountId, int toAccountId, double amount,
                                  String username, String password) {
        return postWithParams("/transfer", username, password,
                "fromAccountId", fromAccountId,
                "toAccountId", toAccountId,
                "amount", amount);
    }

    /**
     * Find transactions by amount.
     */
    public Response getTransactionsByAmount(int accountId, double amount,
                                            String username, String password) {
        return get("/accounts/" + accountId + "/transactions/amount/" + amount, username, password);
    }

    /**
     * Find transactions within a date range.
     *
     * @param fromDate format: MM-dd-yyyy
     * @param toDate   format: MM-dd-yyyy
     */
    public Response getTransactionsByDateRange(int accountId, String fromDate, String toDate,
                                               String username, String password) {
        return get("/accounts/" + accountId + "/transactions/fromDate/" + fromDate
                + "/toDate/" + toDate, username, password);
    }
}