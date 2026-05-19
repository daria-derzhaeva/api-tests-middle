package iteration2;

import io.restassured.RestAssured;
import io.restassured.filter.log.RequestLoggingFilter;
import io.restassured.filter.log.ResponseLoggingFilter;
import org.apache.http.HttpStatus;
import org.assertj.core.api.SoftAssertions;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import specs.RequestSpecs;

import java.util.List;

import static io.restassured.RestAssured.given;

public class BaseTest {

    protected static final String BASE_URL = "http://localhost:4111";
    protected static final String ADMIN_AUTH = "Basic YWRtaW46YWRtaW4=";
    protected static final String PASSWORD = "Dasha2000#";

    protected SoftAssertions softly;

    @BeforeAll
    public static void setupRestAssured() {
        RestAssured.filters(
                List.of(
                        new RequestLoggingFilter(),
                        new ResponseLoggingFilter()
                )
        );
    }

    @BeforeEach
    public void setupSoftAssertions() {
        softly = new SoftAssertions();
    }

    @AfterEach
    public void assertAll() {
        softly.assertAll();
    }

    protected String createUserAndLogin(String username) {
        given()
                .spec(RequestSpecs.authorizedJsonRequestSpec(ADMIN_AUTH))
                .body(String.format("""
                        {
                          "username": "%s",
                          "password": "%s",
                          "role": "USER"
                        }
                        """, username, PASSWORD))
                .post(BASE_URL + "/api/v1/admin/users")
                .then()
                .assertThat()
                .statusCode(HttpStatus.SC_CREATED);

        return given()
                .spec(RequestSpecs.jsonRequestSpec())
                .body(String.format("""
                        {
                          "username": "%s",
                          "password": "%s"
                        }
                        """, username, PASSWORD))
                .post(BASE_URL + "/api/v1/auth/login")
                .then()
                .assertThat()
                .statusCode(HttpStatus.SC_OK)
                .extract()
                .header("Authorization");
    }
}