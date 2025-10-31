package com.bank.entity;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDate;

@Data
@Document(collection = "loans")
public class Loan {
    @Id
    private String id;
    private Long loanAccountNumber;   // unique loan account
    private Long userAccountNumber;   // link to user's account
    private String loanType;          // PERSONAL, HOME, CAR, etc.
    private double loanAmount;        // total loan
    private double remainingAmount;   // how much is left
    private double interestRate;      // annual interest rate
    private int tenureMonths;         // duration in months
    private double emiAmount;         // fixed EMI
    private LocalDate startDate;
    private LocalDate endDate;
    private String status;            // ACTIVE, CLOSED, DEFAULTED
}
