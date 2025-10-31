//package com.bank.service;
//
//import java.util.List;
//
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.stereotype.Service;
//
//import com.bank.entity.Transaction;
//import com.bank.entity.User;
//import com.bank.repository.TransactionRepository;
//import com.bank.repository.UserRepository;
//
//@Service
//public class TransactionServiceImpl implements TransactionService {
//
//    @Autowired
//    private TransactionRepository transactionRepository;
//
//    @Autowired
//    private UserRepository userRepository;
//
//    @Override
//    public Transaction deposit(User user, double amount) {
//        // update balance
//        user.setBalance(user.getBalance() + amount);
//        userRepository.save(user);
//
//        // create transaction
//        Transaction transaction = new Transaction();
//        transaction.setAccountNumber(user.getAccountNumber());
//        transaction.setTransactionType("DEPOSIT");
//        transaction.setAmount(amount);
//        return transactionRepository.save(transaction);
//    }
//
//    @Override
//    public Transaction withdraw(User user, double amount) {
//        if(user.getBalance() < amount) throw new RuntimeException("Insufficient balance");
//
//        user.setBalance(user.getBalance() - amount);
//        userRepository.save(user);
//
//        Transaction transaction = new Transaction();
//        transaction.setAccountNumber(user.getAccountNumber());
//        transaction.setTransactionType("WITHDRAW");
//        transaction.setAmount(amount);
//        return transactionRepository.save(transaction);
//    }
//
//    @Override
//    public Transaction transfer(User sender, Long receiverAccountNumber, double amount) {
//        if(sender.getBalance() < amount) throw new RuntimeException("Insufficient balance");
//
//        User receiver = userRepository.findByAccountNumber(receiverAccountNumber)
//                .orElseThrow(() -> new RuntimeException("Receiver account not found"));
//
//        // update balances
//        sender.setBalance(sender.getBalance() - amount);
//        receiver.setBalance(receiver.getBalance() + amount);
//        userRepository.save(sender);
//        userRepository.save(receiver);
//
//        // create transaction
//        Transaction transaction = new Transaction();
//        transaction.setAccountNumber(sender.getAccountNumber());
//        transaction.setTransactionType("TRANSFER");
//        transaction.setAmount(amount);
//        transaction.setToAccount(receiver.getAccountNumber());
//        return transactionRepository.save(transaction);
//    }
//
//    @Override
//    public List<Transaction> getTransactionHistory(Long accountNumber) {
//        return transactionRepository.findByAccountNumberOrderByTimestampDesc(accountNumber);
//    }
//}


package com.bank.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bank.entity.Transaction;
import com.bank.entity.TransactionType;
import com.bank.entity.User;
import com.bank.repository.TransactionRepository;
import com.bank.repository.UserRepository;

@Service
public class TransactionServiceImpl implements TransactionService {

    @Autowired
    private TransactionRepository transactionRepository;

    @Autowired
    private UserRepository userRepository;

    @Override
    public Transaction deposit(User user, double amount) {
        BigDecimal depositAmount = BigDecimal.valueOf(amount);

        // update balance
        user.setBalance(user.getBalance().add(depositAmount));
        userRepository.save(user);

        // create transaction
        Transaction transaction = new Transaction();
        transaction.setAccountNumber(user.getAccountNumber());
        transaction.setTransactionType(TransactionType.DEPOSIT.name());
        transaction.setAmount(depositAmount.doubleValue()); // still store double in transaction
        transaction.setTimestamp(LocalDateTime.now());

        return transactionRepository.save(transaction);
    }


    @Override
    public Transaction withdraw(User user, double amount) {
        BigDecimal withdrawAmount = BigDecimal.valueOf(amount);

        // check balance
        if (user.getBalance().compareTo(withdrawAmount) < 0) {
            throw new RuntimeException("Insufficient balance");
        }

        // update balance
        user.setBalance(user.getBalance().subtract(withdrawAmount));
        userRepository.save(user);

        // create transaction
        Transaction transaction = new Transaction();
        transaction.setAccountNumber(user.getAccountNumber());
        transaction.setTransactionType(TransactionType.WITHDRAW.name());
        transaction.setAmount(withdrawAmount.doubleValue()); // keep double for transaction amount
        transaction.setTimestamp(LocalDateTime.now());

        return transactionRepository.save(transaction);
    }


    @Override
    public Transaction transfer(User sender, Long receiverAccountNumber, double amount) {
        BigDecimal transferAmount = BigDecimal.valueOf(amount);

        // check balance
        if (sender.getBalance().compareTo(transferAmount) < 0) {
            throw new RuntimeException("Insufficient balance");
        }

        // find receiver
        User receiver = userRepository.findByAccountNumber(receiverAccountNumber)
                .orElseThrow(() -> new RuntimeException("Receiver account not found"));

        // update balances
        sender.setBalance(sender.getBalance().subtract(transferAmount));
        receiver.setBalance(receiver.getBalance().add(transferAmount));
        userRepository.save(sender);
        userRepository.save(receiver);

        // create transaction
        Transaction transferTransaction = new Transaction();
        transferTransaction.setAccountNumber(sender.getAccountNumber());
        transferTransaction.setTransactionType(TransactionType.TRANSFER.name());
        transferTransaction.setAmount(transferAmount.doubleValue()); // keep amount as double for Transaction entity
        transferTransaction.setFromAccount(sender.getAccountNumber());
        transferTransaction.setToAccount(receiver.getAccountNumber());
        transferTransaction.setTimestamp(LocalDateTime.now());

        return transactionRepository.save(transferTransaction);
    }



    @Override
    public List<Transaction> getTransactionHistory(Long accountNumber) {
        // fetch transactions where user is sender, receiver, or account holder
        return transactionRepository.findByAccountNumberOrFromAccountOrToAccountOrderByTimestampDesc(
                accountNumber, accountNumber, accountNumber);
    }
}
