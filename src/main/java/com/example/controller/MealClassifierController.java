package com.example.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.example.model.Meal;
import com.example.model.MealPhoto;
import com.example.service.MealPhotoService;
import com.example.service.UserPastMealsService;
import com.example.service.UserPastMealsService.MealSaveResponse;
import com.example.service.MealClassifierService;

import jakarta.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.util.Map;

@RestController
@RequestMapping("/api/meal")
public class MealClassifierController {

    @Autowired private MealPhotoService mealPhotoService;

    @Autowired private MealClassifierService mealClassifierService;

    @Autowired private UserPastMealsService userPastMealsService;

    @PostMapping("/classifier")
    public ResponseEntity<?> classifyAndSaveMeal(@RequestParam("image") MultipartFile file, HttpServletRequest request) {
        
        Integer userID = (Integer) request.getAttribute("userID");
        System.out.println("Received request for meal classification from userID: " + userID);

        if (userID == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("No active session found!");
        }

        MealPhoto savedPhoto = null;

        try {
            savedPhoto = mealPhotoService.saveMealPhoto(file);

            if (mealPhotoService.isInvalidPhoto(savedPhoto)) {
                mealPhotoService.deleteMealPhoto(savedPhoto);
                return ResponseEntity.badRequest().body("Invalid photo uploaded.");
            }

            Map<String, Object> result = mealClassifierService.classifyAndCheckMeal(file, userID);
            boolean isMealValid = (Boolean) result.get("isValid");
            Integer mealId = ((Number) result.get("mealId")).intValue();

            if (!isMealValid) {
                mealPhotoService.deleteMealPhoto(savedPhoto);
                return ResponseEntity.badRequest().body("This meal is not in your daily plan.");
            }

            MealSaveResponse response = userPastMealsService.createUserPastMeal(mealId, savedPhoto.getPhotoID(), userID);

            switch (response.getStatus()) {
                case SUCCESS:
                    userPastMealsService.updateDailyConsumedMealStatsForUser(userID);

                    // Response oluşturuluyor
                    MealClassificationResponse successResponse = new MealClassificationResponse(
                        "SUCCESS",
                        response.getMeal(),
                        savedPhoto,  
                        "Meal classified and saved successfully."
                    );
                    return ResponseEntity.ok(successResponse);

                case ALREADY_CONSUMED_TODAY:
                    mealPhotoService.deleteMealPhoto(savedPhoto);
                    return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body(Map.of(
                            "status", "ALREADY_CONSUMED",
                            "message", "You have already consumed this meal today."
                        ));
                    
                case MEAL_NOT_FOUND:
                    mealPhotoService.deleteMealPhoto(savedPhoto);
                    return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Meal not found.");
                    
                case USER_NOT_FOUND:
                    mealPhotoService.deleteMealPhoto(savedPhoto);
                    return ResponseEntity.status(HttpStatus.NOT_FOUND).body("User not found.");
                    
                case PHOTO_NOT_FOUND:
                    mealPhotoService.deleteMealPhoto(savedPhoto);
                    return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Photo not found.");

                default:
                    mealPhotoService.deleteMealPhoto(savedPhoto);
                    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("An unexpected error occurred.");
            }

        } catch (IOException e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("File handling error: " + e.getMessage());

        } catch (Exception e) {
            if (savedPhoto != null) mealPhotoService.deleteMealPhoto(savedPhoto);
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Unexpected error: " + e.getMessage());
        }
    }

    
    public class MealClassificationResponse {
        private String status;
        private Meal meal;
        private MealPhoto mealPhoto;
        private String message; 

        // Constructor
        public MealClassificationResponse(String status, Meal meal, MealPhoto mealPhoto, String message) {
            this.status = status;
            this.meal = meal;
            this.mealPhoto = mealPhoto;
            this.message = message;
        }

        // Getter ve Setter metodları
        public String getStatus() {
            return status;
        }

        public void setStatus(String status) {
            this.status = status;
        }

        public Meal getMeal() {
            return meal;
        }

        public void setMeal(Meal meal) {
            this.meal = meal;
        }

        public MealPhoto getMealPhoto() {
            return mealPhoto;
        }

        public void setMealPhoto(MealPhoto mealPhoto) {
            this.mealPhoto = mealPhoto;
        }

        public String getMessage() {
            return message;
        }

        public void setMessage(String message) {
            this.message = message;
        }
    }


}


