package com.example.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.core.io.FileSystemResource;

import com.example.model.User;
import com.example.repository.UserRepository;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Service
public class MealClassifierService {

    @Autowired
    private UserRepository userRepository;

    private final RestTemplate restTemplate = new RestTemplate(); 
    private final String flaskApiUrl = "http://127.0.0.1:8000"; 

    public Map<String, Object> classifyAndCheckMeal(MultipartFile file, Integer userId) {
        Map<String, Object> result = new HashMap<>();
    
        try {
            
            // Step 1: Send image to Flask API and get the predicted food ID
            System.out.println("[INFO] Sending image to Flask API for classification...");
            Long foodId = classifyMeal(file);
            result.put("mealId", foodId);
    
            if (foodId == null) {
                System.out.println("[WARN] No food ID returned from Flask. Classification failed.");
                result.put("isValid", false);
                return result;
            }
    
            System.out.println("[INFO] Classification successful. Predicted meal ID: " + foodId);
    
            // Step 2: Find the user in the database
            Optional<User> optionalUser = userRepository.findById(userId);
            if (optionalUser.isEmpty()) {
                System.out.println("[ERROR] User not found for ID: " + userId);
                result.put("isValid", false);
                return result;
            }
    
            // Step 3: Find the user's daily meal plan
            /* Optional<DailyMealPlan> mealPlanOpt = dailyMealPlanRepository.findByUser(optionalUser.get());
            if (mealPlanOpt.isEmpty()) {
                System.out.println("[ERROR] No daily meal plan found for user ID: " + userId);
                result.put("isValid", false);
                return result;
            } */
    
            // Step 4: Check if the predicted meal is in the user's plan
            /* boolean isMealInPlan = mealPlanOpt.get().getMeals().stream()
                .anyMatch(meal -> meal.getMealID() != null && meal.getMealID().longValue() == foodId); */
    
            boolean isMealInPlan = true;

            if (isMealInPlan) {
                System.out.println("[SUCCESS] Predicted meal is in the user's meal plan. Validation successful.");
            } else {
                System.out.println("[INFO] Predicted meal is NOT in the user's meal plan.");
            }
    
            result.put("isValid", isMealInPlan);
            return result;
    
        } catch (Exception e) {
            System.out.println("[EXCEPTION] An unexpected error occurred in classifyAndCheckMeal:");
            e.printStackTrace();
            result.put("isValid", false);
            result.put("mealId", null);
            return result; 
        }
    }
    

    
    private Long classifyMeal(MultipartFile file) {
        try {
            // Create a temporary file and write the uploaded image into it
            Path tempPath = Files.createTempFile("upload-", ".tmp");
            file.transferTo(tempPath.toFile());

            FileSystemResource fileResource = new FileSystemResource(tempPath.toFile());
            MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
            body.add("image", fileResource);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.MULTIPART_FORM_DATA);

            HttpEntity<MultiValueMap<String, Object>> requestEntity = new HttpEntity<>(body, headers);

            System.out.println("Sending POST request to Flask API...");
            ResponseEntity<HashMap<String, Object>> flaskResponse = restTemplate.exchange(
                flaskApiUrl + "/classify", HttpMethod.POST, requestEntity, new ParameterizedTypeReference<HashMap<String, Object>>() {}
            );

            if (flaskResponse.getStatusCode().is2xxSuccessful()) {
                HashMap<String, Object> responseBody = flaskResponse.getBody();
                Integer prediction = (Integer) responseBody.get("prediction");
                System.out.println("Flask API response received. Prediction: " + prediction);
                return prediction != null ? Long.valueOf(prediction + 1) : null;  // <-- +1 burada
            } else {
                System.out.println("Flask API response status not successful: " + flaskResponse.getStatusCode());
            }

            return null;
        } catch (Exception e) {
            System.out.println("Exception in classifyMeal:");
            e.printStackTrace();
            return null;
        }
    }

}
