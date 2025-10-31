package com.bank.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.bank.entity.Loan;
import com.bank.entity.LoanType;
import com.bank.entity.User;
import com.bank.service.LoanService;
import com.bank.service.UserService;

@RestController
@RequestMapping("/api/loans")
public class LoanController {

    @Autowired
    private LoanService loanService;

    @Autowired
    private UserService userService;

    // 🔹 Preview Loan before applying
    @PostMapping("/calculate-loan")
    public ResponseEntity<Map<String, Object>> calculateLoan(@RequestParam String loanType,
                                                             @RequestParam double loanAmount,
                                                             @RequestParam int tenureMonths) {
        LoanType type;
        try {
            type = LoanType.valueOf(loanType.toUpperCase()); // safe enum conversion
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", "Invalid loan type: " + loanType));
        }

        double interestRate = loanService.calculateInterestRate(type, tenureMonths);
        double emi = loanService.calculateEMI(loanAmount, interestRate, tenureMonths);

        Map<String, Object> response = new HashMap<>();
        response.put("loanType", type.getDisplayName());
        response.put("interestRate", interestRate);
        response.put("emi", Math.round(emi * 100.0) / 100.0);
        response.put("tenureMonths", tenureMonths);

        return ResponseEntity.ok(response);
    }


    // ✅ Apply for a loan
    @PostMapping("/apply")
    public ResponseEntity<Loan> applyLoan(@RequestParam String loanType,
                                          @RequestParam double loanAmount,
                                          @RequestParam int tenureMonths,
                                          @AuthenticationPrincipal UserDetails userDetails) {
        if (userDetails == null) {
            return ResponseEntity.status(401).build();
        }
        User user = userService.getByEmail(userDetails.getUsername());
        Loan created = loanService.applyLoan(user, loanType, loanAmount, tenureMonths);
        return ResponseEntity.ok(created);
    }

    // ✅ Get all loans for authenticated user
    @GetMapping("/my")
    public ResponseEntity<List<Loan>> viewMyLoans(@AuthenticationPrincipal UserDetails userDetails) {
        if (userDetails == null) {
            return ResponseEntity.status(401).build();
        }
        User user = userService.getByEmail(userDetails.getUsername());
        List<Loan> loans = loanService.getUserLoans(user.getAccountNumber());
        return ResponseEntity.ok(loans);
    }

    // ✅ Pay EMI
    @PostMapping("/{loanAccountNumber}/pay-emi")
    public ResponseEntity<Loan> payEmi(@PathVariable("loanAccountNumber") Long loanAccountNumber,
                                       @RequestParam("amount") double amount) {
        Loan updated = loanService.payEMI(loanAccountNumber, amount);
        return ResponseEntity.ok(updated);
    }
}
