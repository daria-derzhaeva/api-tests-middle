package models;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TransferMoneyRequest extends BaseModel {

    private int senderAccountId;
    private int receiverAccountId;
    private double amount;
}