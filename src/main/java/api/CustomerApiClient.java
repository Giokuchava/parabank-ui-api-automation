package api;

import io.restassured.response.Response;

/**
 * API client for ParaBank Customer endpoints.
 *
 * Endpoints covered:
 *  GET  /customers/{customerId}
 *  POST /customers/{customerId}   (update)
 */
public class CustomerApiClient extends ApiClient {

    /**
     * Retrieve customer profile by ID.
     */
    public Response getCustomer(int customerId, String username, String password) {
        return get("/customers/" + customerId, username, password);
    }

    /**
     * Update customer contact info.
     * ParaBank accepts form-encoded body for this endpoint.
     */
    public Response updateCustomer(int customerId, Object customerBody,
                                   String username, String password) {
        return post("/customers/" + customerId, customerBody, username, password);
    }
}