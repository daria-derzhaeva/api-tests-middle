package iteration2;

import models.AccountResponse;
import models.DepositMoneyRequest;
import org.apache.http.HttpStatus;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import requests.AccountRequester;
import specs.RequestSpecs;
import specs.ResponseSpecs;
import utils.RandomData;

import static org.assertj.core.api.Assertions.within;

public class DepositMoneyTest extends BaseTest {

    @Test
    public void userCanDepositMoneyToOwnExistingAccount() {
        String userAuthHeader = createUserAndLogin(RandomData.generateUsername("du"));

        AccountRequester createAccountRequester = new AccountRequester(
                RequestSpecs.authorizedJsonRequestSpec(userAuthHeader),
                ResponseSpecs.createdResponseSpec()
        );

        AccountRequester accountRequester = new AccountRequester(
                RequestSpecs.authorizedJsonRequestSpec(userAuthHeader),
                ResponseSpecs.okResponseSpec()
        );

        AccountResponse createdAccount = createAccountRequester.createAccount()
                .extract()
                .as(AccountResponse.class);

        double balanceBeforeDeposit = accountRequester.getAccountBalance(createdAccount.getId());
        double depositAmount = 200.00;

        DepositMoneyRequest depositMoneyRequest = DepositMoneyRequest.builder()
                .id(createdAccount.getId())
                .balance(depositAmount)
                .build();

        AccountResponse depositMoneyResponse = accountRequester.post(depositMoneyRequest)
                .extract()
                .as(AccountResponse.class);

        double balanceAfterDeposit = accountRequester.getAccountBalance(createdAccount.getId());

        softly.assertThat(depositMoneyResponse.getId()).isEqualTo(createdAccount.getId());
        softly.assertThat(depositMoneyResponse.getBalance()).isCloseTo(balanceBeforeDeposit + depositAmount, within(0.001));
        softly.assertThat(balanceAfterDeposit).isCloseTo(balanceBeforeDeposit + depositAmount, within(0.001));
    }

    @Test
    public void userCanDepositMaximumAllowedAmount() {
        String userAuthHeader = createUserAndLogin(RandomData.generateUsername("dm"));

        AccountRequester createAccountRequester = new AccountRequester(
                RequestSpecs.authorizedJsonRequestSpec(userAuthHeader),
                ResponseSpecs.createdResponseSpec()
        );

        AccountRequester accountRequester = new AccountRequester(
                RequestSpecs.authorizedJsonRequestSpec(userAuthHeader),
                ResponseSpecs.okResponseSpec()
        );

        AccountResponse createdAccount = createAccountRequester.createAccount()
                .extract()
                .as(AccountResponse.class);

        double balanceBeforeDeposit = accountRequester.getAccountBalance(createdAccount.getId());
        double depositAmount = 5000.00;

        DepositMoneyRequest depositMoneyRequest = DepositMoneyRequest.builder()
                .id(createdAccount.getId())
                .balance(depositAmount)
                .build();

        AccountResponse depositMoneyResponse = accountRequester.post(depositMoneyRequest)
                .extract()
                .as(AccountResponse.class);

        double balanceAfterDeposit = accountRequester.getAccountBalance(createdAccount.getId());

        softly.assertThat(depositMoneyResponse.getId()).isEqualTo(createdAccount.getId());
        softly.assertThat(depositMoneyResponse.getBalance()).isCloseTo(balanceBeforeDeposit + depositAmount, within(0.001));
        softly.assertThat(balanceAfterDeposit).isCloseTo(balanceBeforeDeposit + depositAmount, within(0.001));
    }

    @ParameterizedTest
    @ValueSource(doubles = {-200.0, 0.0})
    public void userCannotDepositInvalidAmount(double amount) {
        String userAuthHeader = createUserAndLogin(RandomData.generateUsername("di"));

        AccountRequester createAccountRequester = new AccountRequester(
                RequestSpecs.authorizedJsonRequestSpec(userAuthHeader),
                ResponseSpecs.createdResponseSpec()
        );

        AccountRequester accountOkRequester = new AccountRequester(
                RequestSpecs.authorizedJsonRequestSpec(userAuthHeader),
                ResponseSpecs.okResponseSpec()
        );

        AccountRequester accountBadRequestRequester = new AccountRequester(
                RequestSpecs.authorizedJsonRequestSpec(userAuthHeader),
                ResponseSpecs.badRequestResponseSpec()
        );

        AccountResponse createdAccount = createAccountRequester.createAccount()
                .extract()
                .as(AccountResponse.class);

        double balanceBeforeDeposit = accountOkRequester.getAccountBalance(createdAccount.getId());

        DepositMoneyRequest depositMoneyRequest = DepositMoneyRequest.builder()
                .id(createdAccount.getId())
                .balance(amount)
                .build();

        accountBadRequestRequester.post(depositMoneyRequest);

        double balanceAfterDeposit = accountOkRequester.getAccountBalance(createdAccount.getId());

        softly.assertThat(balanceAfterDeposit).isCloseTo(balanceBeforeDeposit, within(0.001));
    }

    @Test
    public void userCannotDepositMoneyToNonExistingAccount() {
        String userAuthHeader = createUserAndLogin(RandomData.generateUsername("dn"));

        AccountRequester accountRequester = new AccountRequester(
                RequestSpecs.authorizedJsonRequestSpec(userAuthHeader),
                ResponseSpecs.withoutStatusCodeResponseSpec()
        );

        DepositMoneyRequest depositMoneyRequest = DepositMoneyRequest.builder()
                .id(999999)
                .balance(200.00)
                .build();

        accountRequester.post(depositMoneyRequest)
                .statusCode(Matchers.anyOf(
                        Matchers.equalTo(HttpStatus.SC_BAD_REQUEST),
                        Matchers.equalTo(HttpStatus.SC_NOT_FOUND),
                        Matchers.equalTo(HttpStatus.SC_FORBIDDEN)
                ));
    }

    @Test
    public void userCannotDepositMoneyToAnotherUsersAccount() {
        String firstUserAuthHeader = createUserAndLogin(RandomData.generateUsername("do"));
        String secondUserAuthHeader = createUserAndLogin(RandomData.generateUsername("da"));

        AccountRequester secondUserCreateAccountRequester = new AccountRequester(
                RequestSpecs.authorizedJsonRequestSpec(secondUserAuthHeader),
                ResponseSpecs.createdResponseSpec()
        );

        AccountRequester secondUserAccountRequester = new AccountRequester(
                RequestSpecs.authorizedJsonRequestSpec(secondUserAuthHeader),
                ResponseSpecs.okResponseSpec()
        );

        AccountRequester firstUserAccountRequester = new AccountRequester(
                RequestSpecs.authorizedJsonRequestSpec(firstUserAuthHeader),
                ResponseSpecs.withoutStatusCodeResponseSpec()
        );

        AccountResponse secondUserAccount = secondUserCreateAccountRequester.createAccount()
                .extract()
                .as(AccountResponse.class);

        double balanceBeforeDeposit = secondUserAccountRequester.getAccountBalance(secondUserAccount.getId());

        DepositMoneyRequest depositMoneyRequest = DepositMoneyRequest.builder()
                .id(secondUserAccount.getId())
                .balance(200.00)
                .build();

        firstUserAccountRequester.post(depositMoneyRequest)
                .statusCode(Matchers.anyOf(
                        Matchers.equalTo(HttpStatus.SC_BAD_REQUEST),
                        Matchers.equalTo(HttpStatus.SC_FORBIDDEN)
                ));

        double balanceAfterDeposit = secondUserAccountRequester.getAccountBalance(secondUserAccount.getId());

        softly.assertThat(balanceAfterDeposit).isCloseTo(balanceBeforeDeposit, within(0.001));
    }
}