package requests;

import io.restassured.response.ValidatableResponse;
import io.restassured.specification.RequestSpecification;
import io.restassured.specification.ResponseSpecification;
import models.TransferMoneyRequest;

public class MoneyTransferRequester extends Request<TransferMoneyRequest> {

    public MoneyTransferRequester(RequestSpecification requestSpecification,
                                  ResponseSpecification responseSpecification) {
        super(requestSpecification, responseSpecification);
    }

    @Override
    public ValidatableResponse post(TransferMoneyRequest model) {
        return post(model, "/api/v1/accounts/transfer");
    }
}