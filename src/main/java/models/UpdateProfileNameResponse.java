package models;

import lombok.Getter;

@Getter
public class UpdateProfileNameResponse extends BaseModel {

    private String message;
    private Customer customer;

    @Getter
    public static class Customer {
        private String name;
    }
}