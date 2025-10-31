package com.bank.entity;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@Document(collection = "accounts")
public class Account {
    @Id
    private String id;
    private Long accountNumber;
    private double balance = 0.0;
    private String IFSCCode="SBANK001234"; // Static IFSC code for simplicity

    private String userId; // reference to User
}
