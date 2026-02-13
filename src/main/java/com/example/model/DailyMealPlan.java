package com.example.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonManagedReference;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "daily_meal_plans")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DailyMealPlan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(optional = false)
    @JoinColumn(name = "user_id", unique = true)
    private User user;

    @OneToMany(mappedBy = "dailyMealPlan", cascade = CascadeType.ALL, orphanRemoval = true)
     @JsonManagedReference
    private List<Menu> menus; 

    private LocalDate planDate;

    private BigDecimal totalCalories;
    private BigDecimal totalProtein;
    private BigDecimal totalCarbs;
    private BigDecimal totalFat;

    public void setMenus(List<Menu> menus) {
        this.menus = menus == null ? null : new ArrayList<>(menus);
    }

    public void calculateTotals() {
        this.totalCalories = BigDecimal.ZERO;
        this.totalProtein = BigDecimal.ZERO;
        this.totalCarbs = BigDecimal.ZERO;
        this.totalFat = BigDecimal.ZERO;

        if (menus != null) {
            for (Menu menu : menus) {
                if (menu.getMeals() != null) {
                    for (Meal meal : menu.getMeals()) {
                        if (meal.getCalories() != null) {
                            this.totalCalories = this.totalCalories.add(meal.getCalories());
                        }
                        if (meal.getProtein() != null) {
                            this.totalProtein = this.totalProtein.add(meal.getProtein());
                        }
                        if (meal.getCarbohydrates() != null) {
                            this.totalCarbs = this.totalCarbs.add(meal.getCarbohydrates());
                        }
                        if (meal.getFat() != null) {
                            this.totalFat = this.totalFat.add(meal.getFat());
                        }
                    }
                }
            }
        }
    }
}
