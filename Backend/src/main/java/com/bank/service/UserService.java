package com.bank.service;

import com.bank.entity.User;

public interface UserService {
    User register(User user);
    User login(String email, String password);
    User getByEmail(String email);
    User getByAccountNumber(Long accountNumber);
    User updateUser(User user);
 // UserService.java
    void deleteUserByEmail(String email);
    public boolean verifyPassword(String email, String rawPassword); 
}
