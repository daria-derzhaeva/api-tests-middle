package requests;

import io.restassured.response.ValidatableResponse;
import io.restassured.specification.RequestSpecification;
import io.restassured.specification.ResponseSpecification;
import models.BaseModel;

import static io.restassured.RestAssured.given;

public abstract class Request<T extends BaseModel> {

    protected static final String BASE_URL = "http://localhost:4111";

    protected RequestSpecification requestSpecification;
    protected ResponseSpecification responseSpecification;

    public Request(RequestSpecification requestSpecification,
                   ResponseSpecification responseSpecification) {
        this.requestSpecification = requestSpecification;
        this.responseSpecification = responseSpecification;
    }

    protected ValidatableResponse post(T model, String endpoint) {
        return given()
                .spec(requestSpecification)
                .body(model)
                .post(BASE_URL + endpoint)
                .then()
                .spec(responseSpecification);
    }

    protected ValidatableResponse post(String endpoint) {
        return given()
                .spec(requestSpecification)
                .post(BASE_URL + endpoint)
                .then()
                .spec(responseSpecification);
    }

    protected ValidatableResponse put(T model, String endpoint) {
        return given()
                .spec(requestSpecification)
                .body(model)
                .put(BASE_URL + endpoint)
                .then()
                .spec(responseSpecification);
    }

    protected ValidatableResponse get(String endpoint) {
        return given()
                .spec(requestSpecification)
                .get(BASE_URL + endpoint)
                .then()
                .spec(responseSpecification);
    }

    public abstract ValidatableResponse post(T model);
}