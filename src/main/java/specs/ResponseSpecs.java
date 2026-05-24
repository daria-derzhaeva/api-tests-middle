package specs;

import io.restassured.builder.ResponseSpecBuilder;
import io.restassured.specification.ResponseSpecification;
import org.apache.http.HttpStatus;
import org.hamcrest.Matchers;

public class ResponseSpecs {

    public static final String PROFILE_UPDATED_SUCCESSFULLY = "Profile updated successfully";
    public static final String INVALID_PROFILE_NAME_MESSAGE = "Name must contain two words with letters only";

    private ResponseSpecs() {
    }

    public static ResponseSpecification okResponseSpec() {
        return new ResponseSpecBuilder()
                .expectStatusCode(HttpStatus.SC_OK)
                .expectResponseTime(Matchers.lessThan(5000L))
                .build();
    }

    public static ResponseSpecification createdResponseSpec() {
        return new ResponseSpecBuilder()
                .expectStatusCode(HttpStatus.SC_CREATED)
                .expectResponseTime(Matchers.lessThan(5000L))
                .build();
    }

    public static ResponseSpecification badRequestResponseSpec() {
        return new ResponseSpecBuilder()
                .expectStatusCode(HttpStatus.SC_BAD_REQUEST)
                .expectResponseTime(Matchers.lessThan(5000L))
                .build();
    }

    public static ResponseSpecification profileWasUpdatedSpec() {
        return new ResponseSpecBuilder()
                .expectStatusCode(HttpStatus.SC_OK)
                .expectResponseTime(Matchers.lessThan(5000L))
                .expectBody("message", Matchers.equalTo(PROFILE_UPDATED_SUCCESSFULLY))
                .build();
    }

    public static ResponseSpecification invalidProfileNameSpec() {
        return new ResponseSpecBuilder()
                .expectStatusCode(HttpStatus.SC_BAD_REQUEST)
                .expectResponseTime(Matchers.lessThan(5000L))
                .expectBody(Matchers.equalTo(INVALID_PROFILE_NAME_MESSAGE))
                .build();
    }

    public static ResponseSpecification withoutStatusCodeResponseSpec() {
        return new ResponseSpecBuilder()
                .expectResponseTime(Matchers.lessThan(5000L))
                .build();
    }
}