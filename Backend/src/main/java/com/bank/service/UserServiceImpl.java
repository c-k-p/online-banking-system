package com.bank.service;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.Random;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import com.bank.entity.User;
import com.bank.repository.UserRepository;

@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserRepository userRepository;

    private BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    private Random random = new Random();

    @Override
    public User register(User user) {
    	
        // check if email already exists
        if(userRepository.findByEmail(user.getEmail()).isPresent()) {
            throw new RuntimeException("Email is already used. Please enter another email.");
        }
        // hash password
        user.setPassword(passwordEncoder.encode(user.getPassword()));

        // generate unique 11-digit account number
        user.setAccountNumber(generateAccountNumber());

        // default balance
        user.setBalance(BigDecimal.ZERO);

        return userRepository.save(user);
    }

    @Override
    public User login(String email, String password) {
        Optional<User> optionalUser = userRepository.findByEmail(email);
        if(optionalUser.isPresent()) {
            User user = optionalUser.get();
            if(passwordEncoder.matches(password, user.getPassword())) {
                return user;
            }
        }
        return null;
    }

    @Override
    public User getByEmail(String email) {
        return userRepository.findByEmail(email).orElse(null);
    }

    @Override
    public User getByAccountNumber(Long accountNumber) {
        return userRepository.findByAccountNumber(accountNumber).orElse(null);
    }
    
    
    @Override
    public User updateUser(User user) {
        return userRepository.save(user);
    }

 // UserServiceImpl.java
    @Override
    public void deleteUserByEmail(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found with email: " + email));
        userRepository.delete(user);
    }


    // generate 11-digit unique number
    private Long generateAccountNumber() {
        long accountNumber;
        do {
            accountNumber = 10_000_000_000L + (long)(Math.random() * 90_000_000_000L); // 11-digit
        } while(userRepository.findByAccountNumber(accountNumber).isPresent());
        return accountNumber;
    }
    
    
    public boolean verifyPassword(String email, String rawPassword) {
        // Find the user by their email. This returns an Optional<User>.
        return userRepository.findByEmail(email)
            // Use the map() method to get the user object if it exists.
            .map(user -> {
                // If the user exists, safely compare the raw password with the hashed password from the database.
                // BCryptPasswordEncoder.matches() is specifically designed for this.
                return passwordEncoder.matches(rawPassword, user.getPassword());
            })
            // If the user is not found (the Optional is empty), the result of the chain is false.
            .orElse(false);
    }

}
