package iteration2;

import models.AccountResponse;
import models.DepositMoneyRequest;
import models.TransferMoneyRequest;
import org.apache.http.HttpStatus;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import requests.AccountRequester;
import requests.MoneyTransferRequester;
import specs.RequestSpecs;
import specs.ResponseSpecs;
import utils.RandomData;

import static org.assertj.core.api.Assertions.within;

public class TransferMoneyTest extends BaseTest {

    @Test
    public void userCanTransferMoneyToAnotherAccount() {
        String senderAuthHeader = createUserAndLogin(RandomData.generateUsername("ts"));
        String receiverAuthHeader = createUserAndLogin(RandomData.generateUsername("tr"));

        AccountRequester senderCreateAccountRequester = new AccountRequester(
                RequestSpecs.authorizedJsonRequestSpec(senderAuthHeader),
                ResponseSpecs.createdResponseSpec()
        );

        AccountRequester receiverCreateAccountRequester = new AccountRequester(
                RequestSpecs.authorizedJsonRequestSpec(receiverAuthHeader),
                ResponseSpecs.createdResponseSpec()
        );

        AccountRequester senderAccountRequester = new AccountRequester(
                RequestSpecs.authorizedJsonRequestSpec(senderAuthHeader),
                ResponseSpecs.okResponseSpec()
        );

        AccountRequester receiverAccountRequester = new AccountRequester(
                RequestSpecs.authorizedJsonRequestSpec(receiverAuthHeader),
                ResponseSpecs.okResponseSpec()
        );

        MoneyTransferRequester moneyTransferRequester = new MoneyTransferRequester(
                RequestSpecs.authorizedJsonRequestSpec(senderAuthHeader),
                ResponseSpecs.okResponseSpec()
        );

        AccountResponse senderAccount = senderCreateAccountRequester.createAccount()
                .extract()
                .as(AccountResponse.class);

        AccountResponse receiverAccount = receiverCreateAccountRequester.createAccount()
                .extract()
                .as(AccountResponse.class);

        DepositMoneyRequest depositMoneyRequest = DepositMoneyRequest.builder()
                .id(senderAccount.getId())
                .balance(5000.00)
                .build();

        senderAccountRequester.post(depositMoneyRequest);

        double senderBalanceBeforeTransfer = senderAccountRequester.getAccountBalance(senderAccount.getId());
        double receiverBalanceBeforeTransfer = receiverAccountRequester.getAccountBalance(receiverAccount.getId());

        double transferAmount = 100.00;

        TransferMoneyRequest transferMoneyRequest = TransferMoneyRequest.builder()
                .senderAccountId(senderAccount.getId())
                .receiverAccountId(receiverAccount.getId())
                .amount(transferAmount)
                .build();

        moneyTransferRequester.post(transferMoneyRequest);

        double senderBalanceAfterTransfer = senderAccountRequester.getAccountBalance(senderAccount.getId());
        double receiverBalanceAfterTransfer = receiverAccountRequester.getAccountBalance(receiverAccount.getId());

        softly.assertThat(senderBalanceAfterTransfer)
                .isCloseTo(senderBalanceBeforeTransfer - transferAmount, within(0.001));

        softly.assertThat(receiverBalanceAfterTransfer)
                .isCloseTo(receiverBalanceBeforeTransfer + transferAmount, within(0.001));
    }

    @Test
    public void userCanTransferMaximumAllowedAmount() {
        String senderAuthHeader = createUserAndLogin(RandomData.generateUsername("ts"));
        String receiverAuthHeader = createUserAndLogin(RandomData.generateUsername("tr"));

        AccountRequester senderCreateAccountRequester = new AccountRequester(
                RequestSpecs.authorizedJsonRequestSpec(senderAuthHeader),
                ResponseSpecs.createdResponseSpec()
        );

        AccountRequester receiverCreateAccountRequester = new AccountRequester(
                RequestSpecs.authorizedJsonRequestSpec(receiverAuthHeader),
                ResponseSpecs.createdResponseSpec()
        );

        AccountRequester senderAccountRequester = new AccountRequester(
                RequestSpecs.authorizedJsonRequestSpec(senderAuthHeader),
                ResponseSpecs.okResponseSpec()
        );

        AccountRequester receiverAccountRequester = new AccountRequester(
                RequestSpecs.authorizedJsonRequestSpec(receiverAuthHeader),
                ResponseSpecs.okResponseSpec()
        );

        MoneyTransferRequester moneyTransferRequester = new MoneyTransferRequester(
                RequestSpecs.authorizedJsonRequestSpec(senderAuthHeader),
                ResponseSpecs.okResponseSpec()
        );

        AccountResponse senderAccount = senderCreateAccountRequester.createAccount()
                .extract()
                .as(AccountResponse.class);

        AccountResponse receiverAccount = receiverCreateAccountRequester.createAccount()
                .extract()
                .as(AccountResponse.class);

        DepositMoneyRequest firstDepositMoneyRequest = DepositMoneyRequest.builder()
                .id(senderAccount.getId())
                .balance(5000.00)
                .build();

        DepositMoneyRequest secondDepositMoneyRequest = DepositMoneyRequest.builder()
                .id(senderAccount.getId())
                .balance(5000.00)
                .build();

        senderAccountRequester.post(firstDepositMoneyRequest);
        senderAccountRequester.post(secondDepositMoneyRequest);

        double senderBalanceBeforeTransfer = senderAccountRequester.getAccountBalance(senderAccount.getId());
        double receiverBalanceBeforeTransfer = receiverAccountRequester.getAccountBalance(receiverAccount.getId());

        double transferAmount = 10000.00;

        TransferMoneyRequest transferMoneyRequest = TransferMoneyRequest.builder()
                .senderAccountId(senderAccount.getId())
                .receiverAccountId(receiverAccount.getId())
                .amount(transferAmount)
                .build();

        moneyTransferRequester.post(transferMoneyRequest);

        double senderBalanceAfterTransfer = senderAccountRequester.getAccountBalance(senderAccount.getId());
        double receiverBalanceAfterTransfer = receiverAccountRequester.getAccountBalance(receiverAccount.getId());

        softly.assertThat(senderBalanceAfterTransfer)
                .isCloseTo(senderBalanceBeforeTransfer - transferAmount, within(0.001));

        softly.assertThat(receiverBalanceAfterTransfer)
                .isCloseTo(receiverBalanceBeforeTransfer + transferAmount, within(0.001));
    }

    @ParameterizedTest
    @ValueSource(doubles = {10000.01, -100.0, 0.0})
    public void userCannotTransferInvalidAmount(double amount) {
        String senderAuthHeader = createUserAndLogin(RandomData.generateUsername("ts"));
        String receiverAuthHeader = createUserAndLogin(RandomData.generateUsername("tr"));

        AccountRequester senderCreateAccountRequester = new AccountRequester(
                RequestSpecs.authorizedJsonRequestSpec(senderAuthHeader),
                ResponseSpecs.createdResponseSpec()
        );

        AccountRequester receiverCreateAccountRequester = new AccountRequester(
                RequestSpecs.authorizedJsonRequestSpec(receiverAuthHeader),
                ResponseSpecs.createdResponseSpec()
        );

        AccountRequester senderAccountRequester = new AccountRequester(
                RequestSpecs.authorizedJsonRequestSpec(senderAuthHeader),
                ResponseSpecs.okResponseSpec()
        );

        AccountRequester receiverAccountRequester = new AccountRequester(
                RequestSpecs.authorizedJsonRequestSpec(receiverAuthHeader),
                ResponseSpecs.okResponseSpec()
        );

        MoneyTransferRequester moneyTransferRequester = new MoneyTransferRequester(
                RequestSpecs.authorizedJsonRequestSpec(senderAuthHeader),
                ResponseSpecs.badRequestResponseSpec()
        );

        AccountResponse senderAccount = senderCreateAccountRequester.createAccount()
                .extract()
                .as(AccountResponse.class);

        AccountResponse receiverAccount = receiverCreateAccountRequester.createAccount()
                .extract()
                .as(AccountResponse.class);

        DepositMoneyRequest depositMoneyRequest = DepositMoneyRequest.builder()
                .id(senderAccount.getId())
                .balance(5000.00)
                .build();

        senderAccountRequester.post(depositMoneyRequest);

        double senderBalanceBeforeTransfer = senderAccountRequester.getAccountBalance(senderAccount.getId());
        double receiverBalanceBeforeTransfer = receiverAccountRequester.getAccountBalance(receiverAccount.getId());

        TransferMoneyRequest transferMoneyRequest = TransferMoneyRequest.builder()
                .senderAccountId(senderAccount.getId())
                .receiverAccountId(receiverAccount.getId())
                .amount(amount)
                .build();

        moneyTransferRequester.post(transferMoneyRequest);

        double senderBalanceAfterTransfer = senderAccountRequester.getAccountBalance(senderAccount.getId());
        double receiverBalanceAfterTransfer = receiverAccountRequester.getAccountBalance(receiverAccount.getId());

        softly.assertThat(senderBalanceAfterTransfer)
                .isCloseTo(senderBalanceBeforeTransfer, within(0.001));

        softly.assertThat(receiverBalanceAfterTransfer)
                .isCloseTo(receiverBalanceBeforeTransfer, within(0.001));
    }

    @Test
    public void userCannotTransferAmountGreaterThanSenderAccountBalance() {
        String senderAuthHeader = createUserAndLogin(RandomData.generateUsername("ts"));
        String receiverAuthHeader = createUserAndLogin(RandomData.generateUsername("tr"));

        AccountRequester senderCreateAccountRequester = new AccountRequester(
                RequestSpecs.authorizedJsonRequestSpec(senderAuthHeader),
                ResponseSpecs.createdResponseSpec()
        );

        AccountRequester receiverCreateAccountRequester = new AccountRequester(
                RequestSpecs.authorizedJsonRequestSpec(receiverAuthHeader),
                ResponseSpecs.createdResponseSpec()
        );

        AccountRequester senderAccountRequester = new AccountRequester(
                RequestSpecs.authorizedJsonRequestSpec(senderAuthHeader),
                ResponseSpecs.okResponseSpec()
        );

        AccountRequester receiverAccountRequester = new AccountRequester(
                RequestSpecs.authorizedJsonRequestSpec(receiverAuthHeader),
                ResponseSpecs.okResponseSpec()
        );

        MoneyTransferRequester moneyTransferRequester = new MoneyTransferRequester(
                RequestSpecs.authorizedJsonRequestSpec(senderAuthHeader),
                ResponseSpecs.badRequestResponseSpec()
        );

        AccountResponse senderAccount = senderCreateAccountRequester.createAccount()
                .extract()
                .as(AccountResponse.class);

        AccountResponse receiverAccount = receiverCreateAccountRequester.createAccount()
                .extract()
                .as(AccountResponse.class);

        DepositMoneyRequest depositMoneyRequest = DepositMoneyRequest.builder()
                .id(senderAccount.getId())
                .balance(100.00)
                .build();

        senderAccountRequester.post(depositMoneyRequest);

        double senderBalanceBeforeTransfer = senderAccountRequester.getAccountBalance(senderAccount.getId());
        double receiverBalanceBeforeTransfer = receiverAccountRequester.getAccountBalance(receiverAccount.getId());

        TransferMoneyRequest transferMoneyRequest = TransferMoneyRequest.builder()
                .senderAccountId(senderAccount.getId())
                .receiverAccountId(receiverAccount.getId())
                .amount(1000.00)
                .build();

        moneyTransferRequester.post(transferMoneyRequest);

        double senderBalanceAfterTransfer = senderAccountRequester.getAccountBalance(senderAccount.getId());
        double receiverBalanceAfterTransfer = receiverAccountRequester.getAccountBalance(receiverAccount.getId());

        softly.assertThat(senderBalanceAfterTransfer)
                .isCloseTo(senderBalanceBeforeTransfer, within(0.001));

        softly.assertThat(receiverBalanceAfterTransfer)
                .isCloseTo(receiverBalanceBeforeTransfer, within(0.001));
    }

    @Test
    public void userCannotTransferFromNonExistingSenderAccount() {
        String userAuthHeader = createUserAndLogin(RandomData.generateUsername("ts"));

        AccountRequester createAccountRequester = new AccountRequester(
                RequestSpecs.authorizedJsonRequestSpec(userAuthHeader),
                ResponseSpecs.createdResponseSpec()
        );

        AccountRequester accountRequester = new AccountRequester(
                RequestSpecs.authorizedJsonRequestSpec(userAuthHeader),
                ResponseSpecs.okResponseSpec()
        );

        MoneyTransferRequester moneyTransferRequester = new MoneyTransferRequester(
                RequestSpecs.authorizedJsonRequestSpec(userAuthHeader),
                ResponseSpecs.withoutStatusCodeResponseSpec()
        );

        AccountResponse receiverAccount = createAccountRequester.createAccount()
                .extract()
                .as(AccountResponse.class);

        double receiverBalanceBeforeTransfer = accountRequester.getAccountBalance(receiverAccount.getId());

        TransferMoneyRequest transferMoneyRequest = TransferMoneyRequest.builder()
                .senderAccountId(999999)
                .receiverAccountId(receiverAccount.getId())
                .amount(100.00)
                .build();

        moneyTransferRequester.post(transferMoneyRequest)
                .statusCode(Matchers.anyOf(
                        Matchers.equalTo(HttpStatus.SC_BAD_REQUEST),
                        Matchers.equalTo(HttpStatus.SC_NOT_FOUND),
                        Matchers.equalTo(HttpStatus.SC_FORBIDDEN)
                ));

        double receiverBalanceAfterTransfer = accountRequester.getAccountBalance(receiverAccount.getId());

        softly.assertThat(receiverBalanceAfterTransfer)
                .isCloseTo(receiverBalanceBeforeTransfer, within(0.001));
    }

    @Test
    public void userCannotTransferToNonExistingReceiverAccount() {
        String userAuthHeader = createUserAndLogin(RandomData.generateUsername("ts"));

        AccountRequester createAccountRequester = new AccountRequester(
                RequestSpecs.authorizedJsonRequestSpec(userAuthHeader),
                ResponseSpecs.createdResponseSpec()
        );

        AccountRequester accountRequester = new AccountRequester(
                RequestSpecs.authorizedJsonRequestSpec(userAuthHeader),
                ResponseSpecs.okResponseSpec()
        );

        MoneyTransferRequester moneyTransferRequester = new MoneyTransferRequester(
                RequestSpecs.authorizedJsonRequestSpec(userAuthHeader),
                ResponseSpecs.withoutStatusCodeResponseSpec()
        );

        AccountResponse senderAccount = createAccountRequester.createAccount()
                .extract()
                .as(AccountResponse.class);

        DepositMoneyRequest depositMoneyRequest = DepositMoneyRequest.builder()
                .id(senderAccount.getId())
                .balance(500.00)
                .build();

        accountRequester.post(depositMoneyRequest);

        double senderBalanceBeforeTransfer = accountRequester.getAccountBalance(senderAccount.getId());

        TransferMoneyRequest transferMoneyRequest = TransferMoneyRequest.builder()
                .senderAccountId(senderAccount.getId())
                .receiverAccountId(999999)
                .amount(100.00)
                .build();

        moneyTransferRequester.post(transferMoneyRequest)
                .statusCode(Matchers.anyOf(
                        Matchers.equalTo(HttpStatus.SC_BAD_REQUEST),
                        Matchers.equalTo(HttpStatus.SC_NOT_FOUND)
                ));

        double senderBalanceAfterTransfer = accountRequester.getAccountBalance(senderAccount.getId());

        softly.assertThat(senderBalanceAfterTransfer)
                .isCloseTo(senderBalanceBeforeTransfer, within(0.001));
    }
}