package com.example.userservice.controller;

import com.example.userservice.dto.CustomerOrder;
import com.example.userservice.entity.UserDb;
import com.example.userservice.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/addUser")
    public ResponseEntity<String> addUser(@RequestBody UserDb userDb) {
        String response = userService.AddUser(userDb); // Replace null with actual UserDb object
        return ResponseEntity.ok(response);
    }

    @PutMapping("/balance")
    public ResponseEntity<String> updateBalance(
            @RequestParam String email,
            @RequestParam Double newBalance) {
        try {
            String result = userService.updateUserBalance(email, newBalance);
            if (result.contains("successfully")) {
                return ResponseEntity.ok(result);
            } else {
                return ResponseEntity.badRequest().body(result);
            }
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body("Error updating balance: " + e.getMessage());
        }
    }

    // Get user balance
    @GetMapping("/balance")
    public ResponseEntity<String> getBalance(@RequestParam String email) {
        try {
            String result = userService.getUserBalance(email);
            if (result.contains("User balance")) {
                return ResponseEntity.ok(result);
            } else {
                return ResponseEntity.badRequest().body(result);
            }
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body("Error retrieving balance: " + e.getMessage());
        }
    }

    @PostMapping("/order")
    public ResponseEntity<String> placeOrder(@RequestBody CustomerOrder order) {
        // Placeholder implementation
        String response = userService.publishOrderEvent(order);
         return ResponseEntity.ok(response);
    }
}

