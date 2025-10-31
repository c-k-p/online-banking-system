package com.bank.repository;

import com.bank.entity.Loan;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface LoanRepository extends MongoRepository<Loan, String> {
    List<Loan> findByUserAccountNumber(Long accountNumber);
    Optional<Loan> findByLoanAccountNumber(Long loanAccountNumber);
}
