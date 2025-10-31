
package com.bank.entity;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.Data;

import java.time.LocalDateTime;

@Data
@Document(collection = "transactions")
public class Transaction {
    @Id
    private String id;
    private Long accountNumber; // user's account (sender in a transfer)
    private String transactionType; // DEPOSIT, WITHDRAW, TRANSFER
    private double amount;
    private Long toAccount; // for transfers
    private Long fromAccount; // new field to track sender for receiver
    private LocalDateTime timestamp = LocalDateTime.now();
}