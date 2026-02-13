package com.example.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.dto.AccountUpdateDTO;
import com.example.model.LoginRequest;
import com.example.model.User;
import com.example.service.MealSuggestionService;
import com.example.service.MyNutritionService;
import com.example.service.SessionService;
import com.example.service.UserService;

import jakarta.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.GetMapping;

import java.math.BigDecimal;
import java.util.Map;

@RestController
@RequestMapping("/api/user")
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private SessionService sessionService;

    @Autowired
    private MyNutritionService myNutritionService;

    @Autowired
    private MealSuggestionService mealSuggestionService;

    @PostMapping("/register-complete")
    public ResponseEntity<Map<String, Object>> register(@RequestBody User user) {
        System.out.println("registration API call");
        Map<String, Object> result = userService.registerUser(user);

        String status = (String) result.get("status");

        if ("EMAIL_EXISTS".equals(status)) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(result);
        }

        Integer userID = (Integer) result.get("userID");

        myNutritionService.initializeWeeklyStatsIfMissing(userID);
        mealSuggestionService.generateDailyPlanForUser(user);
        
        return ResponseEntity.ok(result);
    }

    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@RequestBody LoginRequest loginRequest) {
        System.out.println("Login attempt for email: " + loginRequest.getEmail());
        try {
            Map<String, Object> response = userService.login(loginRequest);
            System.out.println("Login successful for email: " + loginRequest.getEmail());
            return ResponseEntity.ok(response);
        } catch (UsernameNotFoundException e) {
            System.out.println("Login failed - User not found: " + loginRequest.getEmail());
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("message", "User not found"));
        } catch (BadCredentialsException e) {
            System.out.println("Login failed - Bad credentials for: " + loginRequest.getEmail());
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("message", "Invalid credentials"));
        } catch (Exception e) {
            System.out.println("Login failed - Unexpected error: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("message", "An unexpected error occurred"));
        }
    }

    @GetMapping("/account-details")
    public ResponseEntity<Map<String, Object>> getAccountDetails(HttpServletRequest request) {
        Integer userID = (Integer) request.getAttribute("userID");
        if (userID == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("message", "User is not authenticated"));
        }
        return userService.getAccountDetails(userID);
    }

    @PostMapping("/update-account-details")
    public ResponseEntity<Map<String, Object>> updateAccountDetails(HttpServletRequest request, @RequestBody AccountUpdateDTO dto) {
        Integer userID = (Integer) request.getAttribute("userID");
        if (userID == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("message", "User is not authenticated"));
        }
        return userService.updateAccountDetails(userID, dto);
    }

    @GetMapping("/body-details")
    public ResponseEntity<Map<String, Object>> getBodyDetails(HttpServletRequest request) {
        Integer userID = (Integer) request.getAttribute("userID");
        if (userID == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("message", "User is not authenticated"));
        }
        return userService.getBodyDetails(userID);
    }

    @GetMapping("/session-info")
    public ResponseEntity<?> getSessionInfo(HttpServletRequest request) {
        Integer userID = (Integer) request.getAttribute("userID");
        if (userID == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("message", "No active session found"));
        }
        return ResponseEntity.ok(Map.of("userID", userID));
    }

    @GetMapping("/daily-calorie-need")
    public ResponseEntity<Map<String, Object>> getDailyCalorieNeed(HttpServletRequest request) {
        Integer userID = (Integer) request.getAttribute("userID");
        if (userID == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("message", "User is not authenticated"));
        }
        
        BigDecimal dailyCalories = userService.getDailyCalorieNeed(userID);
        if (dailyCalories == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("message", "Daily calorie need not found"));
        }
        
        return ResponseEntity.ok(Map.of("dailyCaloriesNeeded", dailyCalories));
    }
}

