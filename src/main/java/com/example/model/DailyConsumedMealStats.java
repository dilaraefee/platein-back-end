package com.example.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "daily_consumed_meal_stats")
public class DailyConsumedMealStats {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false)
    private Integer userId;

    @Column(nullable = false)
    private LocalDate date;

    @Builder.Default
    private Double calories = 0.0;

    @Builder.Default
    private Double carbohydrates = 0.0;

    @Builder.Default
    private Double fat = 0.0;

    @Builder.Default
    private Double protein = 0.0;
}
