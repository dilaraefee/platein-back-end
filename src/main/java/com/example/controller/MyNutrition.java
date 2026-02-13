package com.example.controller;

import com.example.service.MyNutritionService;

import jakarta.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;


import java.util.*;

@RestController
@RequestMapping("/api/my-nutrition")
public class MyNutrition {

    @Autowired
    private MyNutritionService nutritionService;

    @GetMapping("/daily-stats")
    public Map<String, Object> getDailyNutritionStats(HttpServletRequest request) {
        Integer userID = (Integer) request.getAttribute("userID");
        System.out.println("Received request for meal classification from userID: " + userID);
    
        if (userID == null) {
            return Map.of(
                "calories", 0.0,
                "nutrition", Collections.emptyList()
            );
        }
    
        return nutritionService.getDailyNutritionStats(userID);
    }
    
}
