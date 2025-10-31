package com.bank.service;

import com.bank.entity.Transaction;
import com.bank.entity.User;

import java.util.List;

public interface TransactionService {
    Transaction deposit(User user, double amount);
    Transaction withdraw(User user, double amount);
    Transaction transfer(User sender, Long receiverAccountNumber, double amount);
    List<Transaction> getTransactionHistory(Long accountNumber);
}
