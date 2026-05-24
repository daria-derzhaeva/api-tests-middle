package iteration2;

import models.AccountResponse;
import models.DepositMoneyRequest;
import models.TransferMoneyRequest;
import org.apache.http.HttpStatus;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import requests.AccountRequester;
import requests.MoneyTransferRequester;
import specs.RequestSpecs;
import specs.ResponseSpecs;
import utils.RandomData;

import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.within;

public class TransferMoneyTest extends BaseTest {

    private static final int NON_EXISTING_ACCOUNT_ID = 999999;

    private static final double MAX_DEPOSIT_ALLOWED_AMOUNT = 5000.00;
    private static final double MAX_TRANSFER_ALLOWED_AMOUNT = 10000.00;
    private static final double MORE_THAN_MAX_TRANSFER_AMOUNT = 10000.01;

    private static final double NEGATIVE_TRANSFER_AMOUNT = -100.00;
    private static final double ZERO_AMOUNT = 0.00;

    private static final double SMALL_DEPOSIT_AMOUNT = 100.00;
    private static final double MORE_THAN_BALANCE_TRANSFER_AMOUNT = 1000.00;

    @Test
    public void userCanTransferMoneyToAnotherAccount() {
        String senderAuthHeader = createUserAndLogin(RandomData.generateUsername());
        String receiverAuthHeader = createUserAndLogin(RandomData.generateUsername());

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

        double transferAmount = RandomData.generateTransferAmount();
        double depositAmount = transferAmount + RandomData.generateDepositAmount();

        DepositMoneyRequest depositMoneyRequest = DepositMoneyRequest.builder()
                .id(senderAccount.getId())
                .balance(depositAmount)
                .build();

        senderAccountRequester.post(depositMoneyRequest);

        double senderBalanceBeforeTransfer = senderAccountRequester.getAccountBalance(senderAccount.getId());
        double receiverBalanceBeforeTransfer = receiverAccountRequester.getAccountBalance(receiverAccount.getId());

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
    @MethodSource("validBoundaryTransferAmounts")
    public void userCanTransferBoundaryAmount(double firstDepositAmount,
                                              double secondDepositAmount,
                                              double transferAmount) {
        String senderAuthHeader = createUserAndLogin(RandomData.generateUsername());
        String receiverAuthHeader = createUserAndLogin(RandomData.generateUsername());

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
                .balance(firstDepositAmount)
                .build();

        DepositMoneyRequest secondDepositMoneyRequest = DepositMoneyRequest.builder()
                .id(senderAccount.getId())
                .balance(secondDepositAmount)
                .build();

        senderAccountRequester.post(firstDepositMoneyRequest);
        senderAccountRequester.post(secondDepositMoneyRequest);

        double senderBalanceBeforeTransfer = senderAccountRequester.getAccountBalance(senderAccount.getId());
        double receiverBalanceBeforeTransfer = receiverAccountRequester.getAccountBalance(receiverAccount.getId());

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
    @MethodSource("invalidTransferAmounts")
    public void userCannotTransferInvalidAmount(double amount) {
        String senderAuthHeader = createUserAndLogin(RandomData.generateUsername());
        String receiverAuthHeader = createUserAndLogin(RandomData.generateUsername());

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

        DepositMoneyRequest firstDepositMoneyRequest = DepositMoneyRequest.builder()
                .id(senderAccount.getId())
                .balance(MAX_DEPOSIT_ALLOWED_AMOUNT)
                .build();

        DepositMoneyRequest secondDepositMoneyRequest = DepositMoneyRequest.builder()
                .id(senderAccount.getId())
                .balance(MAX_DEPOSIT_ALLOWED_AMOUNT)
                .build();

        senderAccountRequester.post(firstDepositMoneyRequest);
        senderAccountRequester.post(secondDepositMoneyRequest);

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
        String senderAuthHeader = createUserAndLogin(RandomData.generateUsername());
        String receiverAuthHeader = createUserAndLogin(RandomData.generateUsername());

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
                .balance(SMALL_DEPOSIT_AMOUNT)
                .build();

        senderAccountRequester.post(depositMoneyRequest);

        double senderBalanceBeforeTransfer = senderAccountRequester.getAccountBalance(senderAccount.getId());
        double receiverBalanceBeforeTransfer = receiverAccountRequester.getAccountBalance(receiverAccount.getId());

        TransferMoneyRequest transferMoneyRequest = TransferMoneyRequest.builder()
                .senderAccountId(senderAccount.getId())
                .receiverAccountId(receiverAccount.getId())
                .amount(MORE_THAN_BALANCE_TRANSFER_AMOUNT)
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
        String userAuthHeader = createUserAndLogin(RandomData.generateUsername());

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
                .senderAccountId(NON_EXISTING_ACCOUNT_ID)
                .receiverAccountId(receiverAccount.getId())
                .amount(RandomData.generateTransferAmount())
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
        String userAuthHeader = createUserAndLogin(RandomData.generateUsername());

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

        double transferAmount = RandomData.generateTransferAmount();
        double depositAmount = transferAmount + RandomData.generateDepositAmount();

        DepositMoneyRequest depositMoneyRequest = DepositMoneyRequest.builder()
                .id(senderAccount.getId())
                .balance(depositAmount)
                .build();

        accountRequester.post(depositMoneyRequest);

        double senderBalanceBeforeTransfer = accountRequester.getAccountBalance(senderAccount.getId());

        TransferMoneyRequest transferMoneyRequest = TransferMoneyRequest.builder()
                .senderAccountId(senderAccount.getId())
                .receiverAccountId(NON_EXISTING_ACCOUNT_ID)
                .amount(transferAmount)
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

    private static Stream<org.junit.jupiter.params.provider.Arguments> validBoundaryTransferAmounts() {
        return Stream.of(
                org.junit.jupiter.params.provider.Arguments.of(
                        MAX_DEPOSIT_ALLOWED_AMOUNT,
                        MAX_DEPOSIT_ALLOWED_AMOUNT,
                        MAX_TRANSFER_ALLOWED_AMOUNT
                )
        );
    }

    private static Stream<Double> invalidTransferAmounts() {
        return Stream.of(
                MORE_THAN_MAX_TRANSFER_AMOUNT,
                NEGATIVE_TRANSFER_AMOUNT,
                ZERO_AMOUNT
        );
    }
}