package com.example.model;

import java.math.BigDecimal;

import jakarta.persistence.*;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.*;

@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer userID;

    @Column(nullable = false, length = 100)
    private String firstName;

    @Column(nullable = false, length = 100)
    private String lastName;

    @Column(nullable = false, unique = true, length = 100)
    private String email;

    @Column(nullable = false, length = 255)
    private String password;

    @Enumerated(EnumType.STRING)
    private Gender gender;

    @Column(nullable = false)
    private Integer age;

    @Column(precision = 5, scale = 2)
    private BigDecimal currentweight;

    @Column(precision = 5, scale = 2)
    private BigDecimal height;

    @Column(precision = 5, scale = 2)
    private BigDecimal goalweight;

    @Column(precision = 4, scale = 3)
    private BigDecimal activityLevel;

    @Column(precision = 6, scale = 2)
    private BigDecimal dailyCaloriesNeeded;

    @Min(1)
    @Max(6)
    @Column(nullable = false)
    private Integer dailyMeals;

    @Enumerated(EnumType.STRING)
    private SleepingPattern sleepingPattern;

    @Min(1)
    @Max(10)
    @Column(nullable = false)
    private Integer waterintake;

    @Enumerated(EnumType.STRING)
    private EatingStyle eatingStyle;

    // True if the user has no health issues
    @Column(nullable = false)
    private boolean noHealthIssues;

    // True if the user has diabetes (Type 1 or 2)
    @Column(nullable = false)
    private boolean diabetes;

    // True if the user has high cholesterol
    @Column(nullable = false)
    private boolean highCholesterol;

    // True if the user has hypertension (high blood pressure)
    @Column(nullable = false)
    private boolean hypertension;

    // True if the user has osteoporosis (low bone density)
    @Column(nullable = false)
    private boolean osteoporosis;

    // True if the user has anemia (iron deficiency)
    @Column(nullable = false)
    private boolean anemia;

    @Column
    private Integer estimatedDaysToGoal;

    //TDEE – Total Daily Energy Expenditure (Harcama)
    //BMR - Basal Metabolic Rate
    // returns daily calories needs
    public int calculateDailyCalorieNeedsWithGoal() {

        if (currentweight == null || height == null || age == null || gender == null || activityLevel == null) {
            throw new IllegalStateException("Missing required fields to calculate daily calorie needs.");
        }

        double weight = currentweight.doubleValue(); // kg
        double heightCm = height.doubleValue(); // cm
        int userAge = age;
    
        double bmr;
    
        if (gender == Gender.MALE) {
            bmr = 10 * weight + 6.25 * heightCm - 5 * userAge + 5;
        } else {
            bmr = 10 * weight + 6.25 * heightCm - 5 * userAge - 161;
        }
    
       double tdee = bmr * activityLevel.doubleValue();
    

        // If there is a target weight and it is different, target calories according to the target
        if (goalweight != null) {
            double goal = goalweight.doubleValue();
            double weightDiff = goal - weight;
    
            // To gain weight: ~+500 calories/day → ~0.5 kg per week
            // To lose weight: ~-500 calories/day → ~0.5 kg per week
            if (Math.abs(weightDiff) >= 1.0) {
                if (weightDiff > 0) {
                    tdee += 500; // gain weight
                } else {
                    tdee -= 500; // lose weight
                }
            }
            // may add additional operations to be more percise 
        }
    
        return (int) Math.round(tdee); // rounded daily calories needs
    }

    public int calculateDaysToReachGoal() {
        if (currentweight == null || goalweight == null || dailyCaloriesNeeded == null) {
            throw new IllegalStateException("Missing required fields to calculate days to reach goal weight.");
        }
    
        double current = currentweight.doubleValue();
        double goal = goalweight.doubleValue();
    
        double weightDiffKg = goal - current;
    
        // Eğer kilo farkı yoksa zaten hedefe ulaşıldı
        if (weightDiffKg == 0) {
            return 0;
        }
    
        // Hedef için 500 kalorilik sapma uygulanmış kabul ediyoruz (günlük)
        double calorieDiffPerDay = 500.0;
    
        // Gerekli toplam kalori farkı (1 kg ≈ 7700 kcal)
        double totalCaloriesNeeded = Math.abs(weightDiffKg) * 7700;
    
        return (int) Math.round(totalCaloriesNeeded / calorieDiffPerDay);
    }
    
}
