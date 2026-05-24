package iteration2;

import models.UpdateProfileNameRequest;
import models.UpdateProfileNameResponse;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import requests.CustomerProfileRequester;
import specs.RequestSpecs;
import specs.ResponseSpecs;
import utils.RandomData;

public class ChangingProfileNameTest extends BaseTest {

    private static final String PROFILE_NAME_POSITIVE_USERNAME_PREFIX = "pnp";
    private static final String PROFILE_NAME_NEGATIVE_USERNAME_PREFIX = "pnn";

    @Test
    public void userCanChangeProfileNameToValidName() {
        String userAuthHeader = createUserAndLogin(
                RandomData.generateUsername(PROFILE_NAME_POSITIVE_USERNAME_PREFIX)
        );

        String expectedName = RandomData.generateValidName();

        UpdateProfileNameRequest updateProfileNameRequest = UpdateProfileNameRequest.builder()
                .name(expectedName)
                .build();

        CustomerProfileRequester customerProfileUpdateRequester = new CustomerProfileRequester(
                RequestSpecs.authorizedJsonRequestSpec(userAuthHeader),
                ResponseSpecs.profileWasUpdatedSpec()
        );

        CustomerProfileRequester customerProfileGetRequester = new CustomerProfileRequester(
                RequestSpecs.authorizedJsonRequestSpec(userAuthHeader),
                ResponseSpecs.okResponseSpec()
        );

        UpdateProfileNameResponse updateProfileNameResponse = customerProfileUpdateRequester.put(updateProfileNameRequest)
                .extract()
                .as(UpdateProfileNameResponse.class);

        String actualName = customerProfileGetRequester.getProfileName();

        softly.assertThat(updateProfileNameResponse.getCustomer().getName())
                .isEqualTo(expectedName);

        softly.assertThat(actualName)
                .isEqualTo(expectedName);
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
        String userAuthHeader = createUserAndLogin(
                RandomData.generateUsername(PROFILE_NAME_NEGATIVE_USERNAME_PREFIX)
        );

        CustomerProfileRequester customerProfileOkRequester = new CustomerProfileRequester(
                RequestSpecs.authorizedJsonRequestSpec(userAuthHeader),
                ResponseSpecs.okResponseSpec()
        );

        CustomerProfileRequester customerProfileBadRequestRequester = new CustomerProfileRequester(
                RequestSpecs.authorizedJsonRequestSpec(userAuthHeader),
                ResponseSpecs.invalidProfileNameSpec()
        );

        String nameBeforeUpdate = customerProfileOkRequester.getProfileName();

        UpdateProfileNameRequest updateProfileNameRequest = UpdateProfileNameRequest.builder()
                .name(name)
                .build();

        customerProfileBadRequestRequester.put(updateProfileNameRequest);

        String nameAfterUpdate = customerProfileOkRequester.getProfileName();

        softly.assertThat(nameAfterUpdate)
                .isEqualTo(nameBeforeUpdate);
    }
}