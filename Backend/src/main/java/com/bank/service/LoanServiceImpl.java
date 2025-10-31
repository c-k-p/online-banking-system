package com.bank.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Random;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bank.entity.Loan;
import com.bank.entity.LoanType;
import com.bank.entity.Transaction;
import com.bank.entity.TransactionType;
import com.bank.entity.User;
import com.bank.repository.LoanRepository;
import com.bank.repository.TransactionRepository;
import com.bank.repository.UserRepository;

@Service
public class LoanServiceImpl implements LoanService {

    @Autowired
    private LoanRepository loanRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TransactionRepository transactionRepository;

    private final Random random = new Random();

    // ✅ Apply for a new loan
    @Override
    public Loan applyLoan(User user, String loanTypeStr, double amount, int tenureMonths) {
        LoanType loanType;
        try {
            loanType = LoanType.valueOf(loanTypeStr.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new RuntimeException("Invalid loan type: " + loanTypeStr);
        }

        double interestRate = calculateInterestRate(loanType, tenureMonths);

        Loan loan = new Loan();
        loan.setLoanAccountNumber(generateLoanAccountNumber());
        loan.setUserAccountNumber(user.getAccountNumber());
        loan.setLoanType(loanType.name());
        loan.setLoanAmount(amount);
        loan.setRemainingAmount(amount);
        loan.setInterestRate(interestRate);
        loan.setTenureMonths(tenureMonths);

        double emi = calculateEMI(amount, interestRate, tenureMonths);
        loan.setEmiAmount(Math.round(emi * 100.0) / 100.0);

        loan.setStartDate(LocalDate.now());
        loan.setEndDate(LocalDate.now().plusMonths(tenureMonths));
        loan.setStatus("ACTIVE");

        return loanRepository.save(loan);
    }

    // ✅ Get all loans for a user
    @Override
    public List<Loan> getUserLoans(Long accountNumber) {
        return loanRepository.findByUserAccountNumber(accountNumber);
    }

    // ✅ Pay EMI (records a transaction also)
    @Override
    public Loan payEMI(Long loanId, double amount) {
        Optional<Loan> optionalLoan = loanRepository.findByLoanAccountNumber(loanId);
        if (optionalLoan.isEmpty()) {
            throw new RuntimeException("Loan not found with ID: " + loanId);
        }

        Loan loan = optionalLoan.get();

        if (!"ACTIVE".equals(loan.getStatus())) {
            throw new RuntimeException("Loan is not active, cannot pay EMI.");
        }

        if (amount < loan.getEmiAmount()) {
            throw new RuntimeException("Amount is less than EMI. Please pay at least " + loan.getEmiAmount());
        }

        // ✅ Deduct from user balance
        User user = userRepository.findByAccountNumber(loan.getUserAccountNumber())
                .orElseThrow(() -> new RuntimeException("User account not found"));

        if (user.getBalance().compareTo(BigDecimal.valueOf(amount)) < 0) {
            throw new RuntimeException("Insufficient balance");
        }

        user.setBalance(user.getBalance().subtract(BigDecimal.valueOf(amount)));
        userRepository.save(user);

        // ✅ Update loan remaining balance
        double newRemaining = loan.getRemainingAmount() - amount;
        loan.setRemainingAmount(newRemaining);

        if (newRemaining <= 0) {
            loan.setRemainingAmount(0.0);
            loan.setStatus("CLOSED");
        }

        Loan updatedLoan = loanRepository.save(loan);

        // ✅ Record EMI transaction
        Transaction emiTxn = new Transaction();
        emiTxn.setAccountNumber(user.getAccountNumber()); // main account for history
        emiTxn.setTransactionType(TransactionType.EMI.name());
        emiTxn.setAmount(amount);
        emiTxn.setFromAccount(user.getAccountNumber());   // user pays
        emiTxn.setToAccount(loan.getLoanAccountNumber()); // loan reference
        emiTxn.setTimestamp(LocalDateTime.now());

        transactionRepository.save(emiTxn);

        return updatedLoan;
    }

    // ✅ Calculate interest
    @Override
    public double calculateInterestRate(LoanType loanType, int tenureMonths) {
        double rate = loanType.getBaseInterestRate();

        if (tenureMonths < 12) {
            rate += 0.5;
        } else if (tenureMonths > 60) {
            rate += 1.0;
        }

        return rate;
    }

    // ✅ EMI calculation
    @Override
    public double calculateEMI(double principal, double annualRate, int tenureMonths) {
        double monthlyRate = annualRate / 12 / 100;
        return (principal * monthlyRate * Math.pow(1 + monthlyRate, tenureMonths)) /
                (Math.pow(1 + monthlyRate, tenureMonths) - 1);
    }

    // ✅ Generate unique loan account number
    private Long generateLoanAccountNumber() {
        long loanAccNumber;
        do {
            loanAccNumber = 1_000_000_000_000L + (long)(random.nextDouble() * 9_000_000_000_000L);
        } while (loanRepository.findByLoanAccountNumber(loanAccNumber).isPresent());
        return loanAccNumber;
    }
}
