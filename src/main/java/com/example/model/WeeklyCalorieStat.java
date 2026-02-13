package com.example.model;

import java.math.BigDecimal;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "weekly_calorie_stats")
public class WeeklyCalorieStat {

    @EmbeddedId
    private WeeklyCalorieStatId id;

    @Column(name = "daily_consumed_calories", nullable = false)
    private BigDecimal dailyConsumedCalories;  // Changed to BigDecimal

    @Column(name = "daily_calorie_need", nullable = false)
    private BigDecimal dailyCalorieNeed;  // Changed to BigDecimal

    // Optionally, add setters or custom methods if needed
}
