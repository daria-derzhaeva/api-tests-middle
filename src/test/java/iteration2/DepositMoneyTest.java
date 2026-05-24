package iteration2;

import models.AccountResponse;
import models.DepositMoneyRequest;
import org.apache.http.HttpStatus;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import requests.AccountRequester;
import specs.RequestSpecs;
import specs.ResponseSpecs;
import utils.RandomData;

import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.within;

public class DepositMoneyTest extends BaseTest {

    private static final int NON_EXISTING_ACCOUNT_ID = 999999;

    private static final double MAX_DEPOSIT_ALLOWED_AMOUNT = 5000.00;
    private static final double NEGATIVE_DEPOSIT_AMOUNT = -200.00;
    private static final double ZERO_AMOUNT = 0.00;

    @Test
    public void userCanDepositMoneyToOwnExistingAccount() {
        String userAuthHeader = createUserAndLogin(RandomData.generateUsername());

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
        double depositAmount = RandomData.generateDepositAmount();

        DepositMoneyRequest depositMoneyRequest = DepositMoneyRequest.builder()
                .id(createdAccount.getId())
                .balance(depositAmount)
                .build();

        AccountResponse depositMoneyResponse = accountRequester.post(depositMoneyRequest)
                .extract()
                .as(AccountResponse.class);

        double balanceAfterDeposit = accountRequester.getAccountBalance(createdAccount.getId());

        softly.assertThat(depositMoneyResponse.getId())
                .isEqualTo(createdAccount.getId());

        softly.assertThat(depositMoneyResponse.getBalance())
                .isCloseTo(balanceBeforeDeposit + depositAmount, within(0.001));

        softly.assertThat(balanceAfterDeposit)
                .isCloseTo(balanceBeforeDeposit + depositAmount, within(0.001));
    }

    @ParameterizedTest
    @MethodSource("validBoundaryDepositAmounts")
    public void userCanDepositBoundaryAmount(double depositAmount) {
        String userAuthHeader = createUserAndLogin(RandomData.generateUsername());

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

        DepositMoneyRequest depositMoneyRequest = DepositMoneyRequest.builder()
                .id(createdAccount.getId())
                .balance(depositAmount)
                .build();

        AccountResponse depositMoneyResponse = accountRequester.post(depositMoneyRequest)
                .extract()
                .as(AccountResponse.class);

        double balanceAfterDeposit = accountRequester.getAccountBalance(createdAccount.getId());

        softly.assertThat(depositMoneyResponse.getId())
                .isEqualTo(createdAccount.getId());

        softly.assertThat(depositMoneyResponse.getBalance())
                .isCloseTo(balanceBeforeDeposit + depositAmount, within(0.001));

        softly.assertThat(balanceAfterDeposit)
                .isCloseTo(balanceBeforeDeposit + depositAmount, within(0.001));
    }

    @ParameterizedTest
    @MethodSource("invalidDepositAmounts")
    public void userCannotDepositInvalidAmount(double amount) {
        String userAuthHeader = createUserAndLogin(RandomData.generateUsername());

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

        softly.assertThat(balanceAfterDeposit)
                .isCloseTo(balanceBeforeDeposit, within(0.001));
    }

    @Test
    public void userCannotDepositMoneyToNonExistingAccount() {
        String userAuthHeader = createUserAndLogin(RandomData.generateUsername());

        AccountRequester accountRequester = new AccountRequester(
                RequestSpecs.authorizedJsonRequestSpec(userAuthHeader),
                ResponseSpecs.withoutStatusCodeResponseSpec()
        );

        DepositMoneyRequest depositMoneyRequest = DepositMoneyRequest.builder()
                .id(NON_EXISTING_ACCOUNT_ID)
                .balance(RandomData.generateDepositAmount())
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
        String firstUserAuthHeader = createUserAndLogin(RandomData.generateUsername());
        String secondUserAuthHeader = createUserAndLogin(RandomData.generateUsername());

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
                .balance(RandomData.generateDepositAmount())
                .build();

        firstUserAccountRequester.post(depositMoneyRequest)
                .statusCode(Matchers.anyOf(
                        Matchers.equalTo(HttpStatus.SC_BAD_REQUEST),
                        Matchers.equalTo(HttpStatus.SC_FORBIDDEN)
                ));

        double balanceAfterDeposit = secondUserAccountRequester.getAccountBalance(secondUserAccount.getId());

        softly.assertThat(balanceAfterDeposit)
                .isCloseTo(balanceBeforeDeposit, within(0.001));
    }

    private static Stream<Double> validBoundaryDepositAmounts() {
        return Stream.of(
                MAX_DEPOSIT_ALLOWED_AMOUNT
        );
    }

    private static Stream<Double> invalidDepositAmounts() {
        return Stream.of(
                NEGATIVE_DEPOSIT_AMOUNT,
                ZERO_AMOUNT
        );
    }
}