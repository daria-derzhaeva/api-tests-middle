package iteration2;

import models.UpdateProfileNameRequest;
import models.UpdateProfileNameResponse;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import requests.CustomerProfileRequester;
import specs.RequestSpecs;
import specs.ResponseSpecs;
import utils.RandomData;

public class ChangingProfileNameTest extends BaseTest {

    @Test
    public void userCanChangeProfileNameToValidName() {
        String userAuthHeader = createUserAndLogin(RandomData.generateUsername("pn"));
        String expectedName = "Darya Der";

        UpdateProfileNameRequest updateProfileNameRequest = UpdateProfileNameRequest.builder()
                .name(expectedName)
                .build();

        CustomerProfileRequester customerProfileRequester = new CustomerProfileRequester(
                RequestSpecs.authorizedJsonRequestSpec(userAuthHeader),
                ResponseSpecs.okResponseSpec()
        );

        UpdateProfileNameResponse updateProfileNameResponse = customerProfileRequester.put(updateProfileNameRequest)
                .extract()
                .as(UpdateProfileNameResponse.class);

        String actualName = customerProfileRequester.getProfileName();

        softly.assertThat(updateProfileNameResponse.getMessage()).isEqualTo("Profile updated successfully");
        softly.assertThat(updateProfileNameResponse.getCustomer().getName()).isEqualTo(expectedName);
        softly.assertThat(actualName).isEqualTo(expectedName);
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "",
            "Darya",
            "Darya Darya Darya",
            "Darya D1",
            "Darya $arya",
            "DaryaDarya"
    })
    public void userCannotChangeProfileNameToInvalidName(String name) {
        String userAuthHeader = createUserAndLogin(RandomData.generateUsername("pi"));

        CustomerProfileRequester customerProfileOkRequester = new CustomerProfileRequester(
                RequestSpecs.authorizedJsonRequestSpec(userAuthHeader),
                ResponseSpecs.okResponseSpec()
        );

        CustomerProfileRequester customerProfileBadRequestRequester = new CustomerProfileRequester(
                RequestSpecs.authorizedJsonRequestSpec(userAuthHeader),
                ResponseSpecs.badRequestResponseSpec()
        );

        String nameBeforeUpdate = customerProfileOkRequester.getProfileName();

        UpdateProfileNameRequest updateProfileNameRequest = UpdateProfileNameRequest.builder()
                .name(name)
                .build();

        customerProfileBadRequestRequester.put(updateProfileNameRequest)
                .body(Matchers.equalTo("Name must contain two words with letters only"));

        String nameAfterUpdate = customerProfileOkRequester.getProfileName();

        softly.assertThat(nameAfterUpdate).isEqualTo(nameBeforeUpdate);
    }
}