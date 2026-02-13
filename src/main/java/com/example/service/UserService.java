package com.example.service;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.example.dto.AccountUpdateDTO;
import com.example.dto.BodyDetailsUpdateDTO;
import com.example.model.LoginRequest;
import com.example.model.User;
import com.example.repository.UserRepository;
import com.example.util.JwtUtil;


@Service
public class UserService {

    @Autowired
    UserRepository  userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtil jwtUtil;

    public Map<String, Object> registerUser(User user) {
        Optional<User> existingUserOpt = userRepository.findByEmail(user.getEmail());

        if (existingUserOpt.isPresent()) {
            return Map.of(
                "status", "EMAIL_EXISTS",
                "message", "Email is already registered."
            );
        }

        System.out.println("Registering user with data:");
        System.out.println("Age: " + user.getAge());
        System.out.println("Weight: " + user.getCurrentweight());
        System.out.println("Height: " + user.getHeight());
        System.out.println("Gender: " + user.getGender());
        System.out.println("ActivityLevel: " + user.getActivityLevel());
        System.out.println("Goal: " + user.getGoalweight());

        // Kullanıcıyı oluştur
        int dailyCalories = user.calculateDailyCalorieNeedsWithGoal();
        user.setDailyCaloriesNeeded(BigDecimal.valueOf(dailyCalories));

        int estimatedDays = user.calculateDaysToReachGoal();
        user.setEstimatedDaysToGoal(estimatedDays);

        String encodedPassword = passwordEncoder.encode(user.getPassword());
        user.setPassword(encodedPassword);

        User savedUser = userRepository.save(user);
        String token = jwtUtil.generateToken(savedUser.getUserID());

        return Map.of(
            "status", "SUCCESS",
            "message", "User registered successfully.",
            "token", token,
            "userID", savedUser.getUserID()
        );
    }
    
    public User updateUser(User user) {
        int dailyCalories = user.calculateDailyCalorieNeedsWithGoal();
        user.setDailyCaloriesNeeded(BigDecimal.valueOf(dailyCalories));
        userRepository.save(user);
        return user;
    }

    public Map<String, Object> login(LoginRequest loginRequest) {
        
        Optional<User> userOpt = userRepository.findByEmail(loginRequest.getEmail());

        if (userOpt.isEmpty()) {
            throw new UsernameNotFoundException("User not found");
        }

        User user = userOpt.get();

        if (!passwordEncoder.matches(loginRequest.getPassword(), user.getPassword())) {
            throw new BadCredentialsException("Invalid credentials");
        }

        String token = jwtUtil.generateToken(user.getUserID());

        Map<String, Object> response = new HashMap<>();
        response.put("token", token);
        response.put("isAdmin", false);
        response.put("userID", user.getUserID());

        return response;
    }


    public ResponseEntity<Map<String, Object>> getAccountDetails(Integer userID) {
        System.out.println("User with ID " + userID + " is requesting account details");
        
        Optional<User> optionalUser = userRepository.findById(userID);
    
        if (optionalUser.isEmpty()) {
            System.out.println("Account details request failed - User not found with ID: " + userID);
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of(
                    "status", "ERROR",
                    "message", "User not found"
                ));
        }
    
        User user = optionalUser.get();
        System.out.println("Successfully retrieved account details for user: " + user.getEmail());
    
        Map<String, Object> response = Map.of(
            "status", "SUCCESS",
            "data", Map.of(
                "FirstName", user.getFirstName(),
                "LastName", user.getLastName(),
                "Email", user.getEmail(),
                "Password", "********"
            )
        );
    
        return ResponseEntity.ok(response);
    }

    public ResponseEntity<Map<String, Object>> updateAccountDetails(Integer userID, AccountUpdateDTO dto) {
        Optional<User> optionalUser = userRepository.findById(userID);
        if (optionalUser.isEmpty()) {
            System.out.println("User not found for ID: " + userID);
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("message", "User not found"));
        }

        User user = optionalUser.get();

        boolean isPasswordUpdateRequested = dto.getCurrentPassword() != null && !dto.getCurrentPassword().isBlank();

        if (isPasswordUpdateRequested) {
            if (!passwordEncoder.matches(dto.getCurrentPassword(), user.getPassword())) {
                System.out.println("Current password incorrect!");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("message", "Current password is incorrect"));
            }

            if (dto.getNewPassword() != null && dto.getNewPassword().equals(dto.getCurrentPassword())) {
                System.out.println("New password is the same as current password!");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("message", "New password must be different from the current password"));
            }

            if (dto.getNewPassword() != null && !dto.getNewPassword().isBlank()) {
                user.setPassword(passwordEncoder.encode(dto.getNewPassword()));
                System.out.println("Password updated.");
            }
        }

        if (dto.getFirstName() != null) user.setFirstName(dto.getFirstName());
        if (dto.getLastName() != null) user.setLastName(dto.getLastName());
        if (dto.getEmail() != null) user.setEmail(dto.getEmail());

        userRepository.save(user);

        return ResponseEntity.ok(Map.of("message", "Account details updated successfully"));
    }

    public ResponseEntity<Map<String, Object>> updateBodyDetails(Integer userID, BodyDetailsUpdateDTO dto) {

        Optional<User> optionalUser = userRepository.findById(userID);
        if (optionalUser.isEmpty()) {
            return ResponseEntity.status(404).body(Map.of("message", "User not found."));
        }

        User user = optionalUser.get();

        user.setGender(dto.getGender());
        user.setAge(dto.getAge());
        user.setCurrentweight(dto.getCurrentweight());
        user.setHeight(dto.getHeight());
        user.setGoalweight(dto.getGoalweight());
        user.setDailyMeals(dto.getDailyMeals());
        user.setSleepingPattern(dto.getSleepingPattern());
        user.setWaterintake(dto.getWaterintake());
        user.setEatingStyle(dto.getEatingStyle());
        user.setActivityLevel(dto.getActivityLevel());

        user.setNoHealthIssues(dto.isNoHealthIssues());
        user.setDiabetes(dto.isDiabetes());
        user.setHighCholesterol(dto.isHighCholesterol());
        user.setHypertension(dto.isHypertension());
        user.setOsteoporosis(dto.isOsteoporosis());
        user.setAnemia(dto.isAnemia());

        user.setDailyCaloriesNeeded(BigDecimal.valueOf(user.calculateDailyCalorieNeedsWithGoal()));
        user.setEstimatedDaysToGoal(user.calculateDaysToReachGoal());

        userRepository.save(user);

        return ResponseEntity.ok(Map.of("message", "Body details updated successfully."));
    }

    public ResponseEntity<Map<String, Object>> getBodyDetails(Integer userID) {
        Optional<User> optionalUser = userRepository.findById(userID);
        if (optionalUser.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of(
                    "status", "ERROR",
                    "message", "User not found"
                ));
        }

        User user = optionalUser.get();
        
        Map<String, Object> response = Map.of(
            "status", "SUCCESS",
            "data", Map.ofEntries(
                Map.entry("Gender", user.getGender()),
                Map.entry("Age", user.getAge()),
                Map.entry("Weight", user.getCurrentweight()),
                Map.entry("Height", user.getHeight()),
                Map.entry("WeightGoal", user.getGoalweight()),
                Map.entry("DailyMeals", user.getDailyMeals()),
                Map.entry("SleepingPattern", user.getSleepingPattern()),
                Map.entry("DailyWaterIntake", user.getWaterintake()),
                Map.entry("EatingStyle", user.getEatingStyle()),
                Map.entry("ActivityLevel", user.getActivityLevel()),
                Map.entry("NoHealthIssues", user.isNoHealthIssues()),
                Map.entry("Diabetes", user.isDiabetes()),
                Map.entry("HighCholesterol", user.isHighCholesterol()),
                Map.entry("Hypertension", user.isHypertension()),
                Map.entry("Osteoporosis", user.isOsteoporosis()),
                Map.entry("Anemia", user.isAnemia())
            )
        );

        return ResponseEntity.ok(response);
    }

    public BigDecimal getDailyCalorieNeed(Integer userId) {
        Optional<User> optionalUser = userRepository.findById(userId);
        if (optionalUser.isEmpty()) {
            return null;
        }
        return optionalUser.get().getDailyCaloriesNeeded();
    }

    public User getUserById(Integer userId) {
        return userRepository.findById(userId)
            .orElseThrow(() -> new RuntimeException("No user found: " + userId));
    }
    
}