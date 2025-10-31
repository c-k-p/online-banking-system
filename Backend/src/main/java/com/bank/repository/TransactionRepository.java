//package com.bank.repository;
//
//import com.bank.entity.Transaction;
//import org.springframework.data.mongodb.repository.MongoRepository;
//
//import java.util.List;
//
//public interface TransactionRepository extends MongoRepository<Transaction, String> {
//    List<Transaction> findByAccountNumberOrderByTimestampDesc(Long accountNumber);
//}
package com.bank.repository;

import com.bank.entity.Transaction;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface TransactionRepository extends MongoRepository<Transaction, String> {
    // This is the updated query to find transactions where the user is either the sender OR the receiver
    List<Transaction> findByAccountNumberOrFromAccountOrToAccountOrderByTimestampDesc(Long accountNumber, Long fromAccount, Long toAccount);
}
