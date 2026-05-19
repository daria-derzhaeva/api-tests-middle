package requests;

import io.restassured.response.Response;
import io.restassured.response.ValidatableResponse;
import io.restassured.specification.RequestSpecification;
import io.restassured.specification.ResponseSpecification;
import models.UpdateProfileNameRequest;

public class CustomerProfileRequester extends Request<UpdateProfileNameRequest> {

    public CustomerProfileRequester(RequestSpecification requestSpecification,
                                    ResponseSpecification responseSpecification) {
        super(requestSpecification, responseSpecification);
    }

    @Override
    public ValidatableResponse post(UpdateProfileNameRequest model) {
        return put(model);
    }

    public ValidatableResponse put(UpdateProfileNameRequest model) {
        return put(model, "/api/v1/customer/profile");
    }

    public ValidatableResponse getProfile() {
        return get("/api/v1/customer/profile");
    }

    public String getProfileName() {
        Response response = getProfile()
                .extract()
                .response();

        String name = response.path("customer.name");

        if (name == null) {
            name = response.path("name");
        }

        return name;
    }
}