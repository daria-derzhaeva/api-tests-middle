package requests;

import io.restassured.response.ValidatableResponse;
import io.restassured.specification.RequestSpecification;
import io.restassured.specification.ResponseSpecification;
import models.DepositMoneyRequest;

public class AccountRequester extends Request<DepositMoneyRequest> {

    public AccountRequester(RequestSpecification requestSpecification,
                            ResponseSpecification responseSpecification) {
        super(requestSpecification, responseSpecification);
    }

    @Override
    public ValidatableResponse post(DepositMoneyRequest model) {
        return post(model, "/api/v1/accounts/deposit");
    }

    public ValidatableResponse createAccount() {
        return post("/api/v1/accounts");
    }

    public ValidatableResponse getAccounts() {
        return get("/api/v1/customer/accounts");
    }

    public double getAccountBalance(int accountId) {
        Number balance = getAccounts()
                .extract()
                .path("find { it.id == " + accountId + " }.balance");

        return balance.doubleValue();
    }
}