

package api;
import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.RestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.filter.log.LogDetail;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import utils.ConfigReader;



/**
 * Base API client that configures RestAssured and provides
 * convenience methods for GET/POST/PUT/DELETE calls.
 *
 * ParaBank REST API base: /parabank/services/bank
 */
public class ApiClient {

    private static final Logger log = LoggerFactory.getLogger(ApiClient.class);
    protected static RequestSpecification requestSpec;

    static {
        String baseUri = ConfigReader.getInstance().getApiBaseUrl();
        RestAssured.enableLoggingOfRequestAndResponseIfValidationFails();

        requestSpec = new RequestSpecBuilder()
                .setBaseUri(baseUri)
                .setContentType(ContentType.JSON)
                .setAccept(ContentType.JSON)
                .addFilter(new AllureRestAssured())
                .log(LogDetail.ALL)
                .build();

        log.info("ApiClient initialised with base URI: {}", baseUri);
    }

    protected Response get(String path) {
        return RestAssured.given()
                .spec(requestSpec)
                .when()
                .get(path)
                .then()
                .log().all()
                .extract().response();
    }

    protected Response get(String path, String username, String password) {
        return RestAssured.given()
                .spec(requestSpec)
                .auth().basic(username, password)
                .when()
                .get(path)
                .then()
                .log().all()
                .extract().response();
    }

    protected Response post(String path, Object body, String username, String password) {
        return RestAssured.given()
                .spec(requestSpec)
                .auth().basic(username, password)
                .body(body)
                .when()
                .post(path)
                .then()
                .log().all()
                .extract().response();
    }

    protected Response postWithParams(String path, String username, String password, Object... params) {
        RequestSpecification req = RestAssured.given()
                .spec(requestSpec)
                .auth().basic(username, password);
        // params are key-value pairs
        for (int i = 0; i < params.length - 1; i += 2) {
            req.queryParam(params[i].toString(), params[i + 1]);
        }
        return req.when()
                .post(path)
                .then()
                .log().all()
                .extract().response();
    }
}