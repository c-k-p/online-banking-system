
package com.bank.controller;

import java.io.IOException;
import java.math.RoundingMode;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.bank.entity.User;
import com.bank.files.FileService; // ✅ NEW
import com.bank.service.UserService;
import com.fasterxml.jackson.databind.ObjectMapper;

@RestController
@RequestMapping("/api/users")
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private FileService fileService; // ✅ NEW

    @GetMapping("/profile")
    public ResponseEntity<User> getProfile(java.security.Principal principal) {
        String email = principal.getName();
        User user = userService.getByEmail(email);
        if (user == null) return ResponseEntity.notFound().build();
        user.setBalance(user.getBalance().setScale(2, RoundingMode.HALF_UP));

        return ResponseEntity.ok(user);
    }

    @GetMapping("/{email}")
    public ResponseEntity<User> getUserByEmail(@PathVariable String email) {
        User user = userService.getByEmail(email);
        return ResponseEntity.ok(user);
    }

    @PutMapping(value = "/{email}", consumes = "multipart/form-data")
    public ResponseEntity<User> updateUser(
            @PathVariable String email,
            @RequestPart("user") String userJson,
            @RequestPart(value = "file", required = false) MultipartFile file) throws IOException {

        ObjectMapper mapper = new ObjectMapper();
        User updatedUser = mapper.readValue(userJson, User.class);

        User existingUser = userService.getByEmail(email);
        if (existingUser == null) {
            return ResponseEntity.notFound().build();
        }

        existingUser.setName(updatedUser.getName());
        existingUser.setContact(updatedUser.getContact());
        existingUser.setPincode(updatedUser.getPincode());

        existingUser.setAddress(updatedUser.getAddress());

        if (file != null && !file.isEmpty()) {
            // delete old file if exists
            if (existingUser.getImageId() != null && !existingUser.getImageId().isBlank()) {
                fileService.delete(existingUser.getImageId());
            }
            String imageId = fileService.save(file);
            existingUser.setImageId(imageId);
        }

        User savedUser = userService.updateUser(existingUser);
        return ResponseEntity.ok(savedUser);
    }
}
