package com.bank.service;

import java.util.List;

import com.bank.entity.Loan;
import com.bank.entity.LoanType;
import com.bank.entity.User;

public interface LoanService {
    Loan applyLoan(User user, String loanType, double amount, int tenureMonths); // removed interestRate
    List<Loan> getUserLoans(Long accountNumber);
    Loan payEMI(Long loanId, double amount);

    double calculateInterestRate(LoanType loanType, int tenureMonths);
    double calculateEMI(double principal, double annualRate, int tenureMonths);
}

