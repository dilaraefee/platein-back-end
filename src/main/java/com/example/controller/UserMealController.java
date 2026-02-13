package com.example.controller;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestBody;
//import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
//import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.dto.UserPastMealDTO;
import com.example.model.DailyMealPlan;
import com.example.service.MealSuggestionService;
import com.example.service.UserPastMealsService;
//import com.example.service.UserPastMealsService;
import com.example.service.UserService;

import jakarta.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/api/user")
public class UserMealController {

    @Autowired
    private UserService user;

    //@Autowired
    //private UserPastMealsService userPastMealsService;

    @Autowired
    private MealSuggestionService mealSuggestionService;

    @Autowired
    private UserPastMealsService userPastMealsService;

    // Creates a daily meal plan for a specific user ID. 
    // This method returns a list of suggested meals along with their detailed information, 
    // including the total nutritional values such as:
    // - totalCalories: The total number of calories in the meal plan
    // - totalCarbs: The total amount of carbohydrates in the meal plan
    // - totalFat: The total amount of fat in the meal plan
    // - totalProtein: The total amount of protein in the meal plan
    // and user info (can be chnaged)
    @GetMapping("/daily-meal-plan")
    public ResponseEntity<DailyMealPlan> createOrUpdateDailyMealPlan(HttpServletRequest request) {
        Integer userId = (Integer) request.getAttribute("userID");
        if (userId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        System.out.println("Preparing meal-plan for user with id: " + userId);
        DailyMealPlan plan = mealSuggestionService.createOrUpdateDailyMealPlanForUser(user.getUserById(userId));
        return ResponseEntity.ok(plan);
    }

    @GetMapping("/past-meals")
    public ResponseEntity<List<UserPastMealDTO>> getUserPastMeals(HttpServletRequest request) {
        Integer userId = (Integer) request.getAttribute("userID");
        if (userId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        List<UserPastMealDTO> pastMeals = userPastMealsService.getUserPastMeal(userId);
        return ResponseEntity.ok(pastMeals);
    }

    @DeleteMapping("/delete-meal")
    public ResponseEntity<?> deleteUserMeal(@RequestBody Map<String, String> requestBody, HttpServletRequest request) {
        Integer userID = (Integer) request.getAttribute("userID");
        if (userID == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        String mealName = requestBody.get("mealName");
        if (mealName == null || mealName.isEmpty()) {
            return ResponseEntity.badRequest().body("Meal name is required");
        }

        

        boolean deleted = userPastMealsService.deleteUserMealByName(userID, mealName);
        if (deleted) {
            userPastMealsService.updateDailyConsumedMealStatsForUser(userID);
            return ResponseEntity.ok("Meal deleted successfully");
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Meal not found for today");
        }
    }

}
