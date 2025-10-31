package com.bank.controller;

import com.bank.entity.Transaction;
import com.bank.entity.User;
import com.bank.security.CustomUserDetails;
import com.bank.service.TransactionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/transaction")
public class TransactionController {

    @Autowired
    private TransactionService transactionService;

    @PostMapping("/deposit")
    public Transaction deposit(Authentication authentication, @RequestParam double amount) {
        User user = ((CustomUserDetails) authentication.getPrincipal()).getUser();
        return transactionService.deposit(user, amount);
    }

    @PostMapping("/withdraw")
    public Transaction withdraw(Authentication authentication, @RequestParam double amount) {
        User user = ((CustomUserDetails) authentication.getPrincipal()).getUser();
        return transactionService.withdraw(user, amount);
    }

    @PostMapping("/transfer")
    public Transaction transfer(Authentication authentication,
                                @RequestParam Long toAccount, // changed to Long
                                @RequestParam double amount) {
        User sender = ((CustomUserDetails) authentication.getPrincipal()).getUser();
        return transactionService.transfer(sender, toAccount, amount);
    }

    @GetMapping("/history")
    public List<Transaction> getHistory(Authentication authentication) {
        User user = ((CustomUserDetails) authentication.getPrincipal()).getUser();
        return transactionService.getTransactionHistory(user.getAccountNumber());
    }
}
