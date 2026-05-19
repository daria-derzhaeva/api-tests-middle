package models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Getter;

@Getter
@JsonIgnoreProperties(ignoreUnknown = true)
public class AccountResponse extends BaseModel {

    private int id;
    private String accountNumber;
    private double balance;
}