//
//
//package com.bank.controller;
//
//import java.io.IOException;
//import java.util.Map;
//
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.http.HttpStatus;
//import org.springframework.http.ResponseEntity;
//import org.springframework.web.bind.annotation.PostMapping;
//import org.springframework.web.bind.annotation.RequestBody;
//import org.springframework.web.bind.annotation.RequestHeader; // ✅ Import for Authorization header
//import org.springframework.web.bind.annotation.RequestMapping;
//import org.springframework.web.bind.annotation.RequestPart;
//import org.springframework.web.bind.annotation.RestController;
//import org.springframework.web.multipart.MultipartFile;
//
//import com.bank.entity.User;
//import com.bank.security.JWTUtil;
//import com.bank.service.UserService;
//import com.cloudinary.Cloudinary;
//import com.cloudinary.utils.ObjectUtils;
//import com.fasterxml.jackson.databind.ObjectMapper;
//
//@RestController
//@RequestMapping("/api/auth")
//public class AuthController {
//
//    @Autowired
//    private UserService userService;
//
//    @Autowired
//    private Cloudinary cloudinary;
//
//    @Autowired
//    private JWTUtil jwtUtil;
//
//    // ✅ Register
//    @PostMapping("/register")
//    public ResponseEntity<User> registerUser(
//            @RequestPart("user") String userJson,
//            @RequestPart(value = "file", required = false) MultipartFile file) throws IOException {
//
//        ObjectMapper mapper = new ObjectMapper();
//        User user = mapper.readValue(userJson, User.class);
//
//        if (file != null && !file.isEmpty()) {
//            Map uploadResult = cloudinary.uploader().upload(file.getBytes(), ObjectUtils.emptyMap());
//            String imageUrl = uploadResult.get("url").toString();
//            user.setPhoto(imageUrl);
//        }
//
//        User savedUser = userService.register(user);
//        return ResponseEntity.ok(savedUser);
//    }
//
//    // ✅ Login
//    @PostMapping("/login")
//    public ResponseEntity<?> login(@RequestBody User loginRequest) {
//        User user = userService.login(loginRequest.getEmail(), loginRequest.getPassword());
//        if (user == null) {
//            return ResponseEntity.status(401).body("Invalid credentials");
//        }
//
//        String token = jwtUtil.generateToken(user.getEmail());
//        user.setPassword(null);
//
//        return ResponseEntity.ok(Map.of(
//            "token", token,
//            "user", user
//        ));
//    }
//
//    // ---
//    
//    // ✅ NEW ENDPOINT: Verify Password for an authenticated user
//    @PostMapping("/verify-password")
//    public ResponseEntity<?> verifyPassword(
//            @RequestHeader("Authorization") String tokenHeader,
//            @RequestBody Map<String, String> request) {
//        try {
//            // Extract the user's email from the JWT token
//            String token = tokenHeader.replace("Bearer ", "");
//            String email = jwtUtil.extractUsername(token);
//
//            if (email == null) {
//                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid or expired token.");
//            }
//
//            // Get the password from the request body
//            String password = request.get("password");
//            if (password == null || password.isEmpty()) {
//                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Password field is required.");
//            }
//
//            // Call a new service method to check the password against the one in the database
//            boolean isPasswordCorrect = userService.verifyPassword(email, password);
//
//            if (isPasswordCorrect) {
//                return ResponseEntity.ok("Password verified successfully.");
//            } else {
//                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid password.");
//            }
//        } catch (Exception e) {
//            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("An error occurred during verification.");
//        }
//    }
//}

//
package com.bank.controller;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.bank.entity.User;
import com.bank.files.FileService; // ✅ NEW
import com.bank.security.JWTUtil;
import com.bank.service.UserService;
import com.fasterxml.jackson.databind.ObjectMapper;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private UserService userService;

    @Autowired
    private JWTUtil jwtUtil;

    @Autowired
    private FileService fileService; // ✅ NEW


    // ✅ Register User
    @PostMapping(value = "/register", consumes = "multipart/form-data")
    public ResponseEntity<?> registerUser(
            @RequestPart("user") String userJson,
            @RequestPart(value = "file", required = false) MultipartFile file) throws IOException {

        ObjectMapper mapper = new ObjectMapper();
        User user = mapper.readValue(userJson, User.class);

        // Manual validation since multipart/form-data
        List<String> errors = new ArrayList<>();

        if (user.getName() == null || user.getName().isBlank()) {
            errors.add("Name is required");
        } else {
            if (user.getName().length() < 3) {
                errors.add("Name must be at least 3 characters long");
            }
            if (!user.getName().matches("^[a-zA-Z\\s]+$")) {
                errors.add("Name can only contain letters and spaces");
            }
        }
        if (user.getEmail() == null || !user.getEmail().matches(
                "^[a-zA-Z0-9._%+-]+@(gmail\\.com|yahoo\\.com|outlook\\.com|hotmail\\.com|live\\.com|example\\.org)$"))
            errors.add("Invalid email format. Allowed domains: gmail.com, yahoo.com, outlook.com, hotmail.com, live.com, example.org");
        if (user.getPassword() == null || user.getPassword().isBlank()) {
            errors.add("Password is required");
        } else if (!user.getPassword().matches("^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]+$")) {
            errors.add("Password must contain at least one uppercase letter, one lowercase letter, one digit, and one special character (@$!%*?&)");
        } else if (user.getPassword().length() < 8) {
            errors.add("Password must be at least 8 characters long");
        }
        if (user.getAddress() == null || !user.getAddress().matches("^[a-zA-Z0-9\\s,.-]+$"))
            errors.add("Address can only contain letters, numbers, spaces, commas, dots, and hyphens");
        if (user.getContact() == null || !user.getContact().matches("\\d{10}"))
            errors.add("Contact number must be exactly 10 digits");
        if (user.getPincode() == null || !user.getPincode().matches("\\d{6}"))
            errors.add("Pincode must be exactly 6 digits");

        if (!errors.isEmpty()) {
            return ResponseEntity.badRequest().body(errors);
        }

        // Save file if present
        if (file != null && !file.isEmpty()) {
            String imageId = fileService.save(file);
            user.setImageId(imageId);
        }

        // Register user
        User savedUser = userService.register(user);
        savedUser.setPassword(null); // Do not return password

        return ResponseEntity.ok(savedUser);
    }



    // ✅ Login (unchanged)
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody User loginRequest) {
        User user = userService.login(loginRequest.getEmail(), loginRequest.getPassword());
        if (user == null) {
            return ResponseEntity.status(401).body("Invalid credentials");
        }
        String token = jwtUtil.generateToken(user.getEmail());
        user.setPassword(null);
        return ResponseEntity.ok(Map.of("token", token, "user", user));
    }

    // ✅ Verify password (unchanged)
    @PostMapping("/verify-password")
    public ResponseEntity<?> verifyPassword(
            @RequestHeader("Authorization") String tokenHeader,
            @RequestBody Map<String, String> request) {
        try {
            String token = tokenHeader.replace("Bearer ", "");
            String email = jwtUtil.extractUsername(token);
            if (email == null) {
                return ResponseEntity.status(401).body("Invalid or expired token.");
            }
            String password = request.get("password");
            if (password == null || password.isEmpty()) {
                return ResponseEntity.badRequest().body("Password field is required.");
            }
            boolean ok = userService.verifyPassword(email, password);
            return ok ? ResponseEntity.ok("Password verified successfully.")
                      : ResponseEntity.status(401).body("Invalid password.");
        } catch (Exception e) {
            return ResponseEntity.status(500).body("An error occurred during verification.");
        }
    }
}
