package com.bank.dto;

import lombok.Data;

@Data
public class RegisterRequest {
    private String name;
    private String email;
    private String password;
    private String address;
    private String contact;
    private String photo;
    private String IFSCCode="SBANK001234"; // Static IFSC code for simplicity

}


