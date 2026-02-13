package com.example.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PastMealDTO {
    private Integer mealID;
    private String mealName;
    private int calories;
    private double protein;
    private double fat;
    private double carbohydrates;
    private String mealImage;
}
