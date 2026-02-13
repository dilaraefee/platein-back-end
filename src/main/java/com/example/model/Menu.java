package com.example.model;

import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonBackReference;

@Entity
@Table(name = "menus")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Menu {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "daily_meal_plan_id")
    @JsonBackReference
    private DailyMealPlan dailyMealPlan;

    @ManyToMany
    @JoinTable(
        name = "menu_meals",
        joinColumns = @JoinColumn(name = "menu_id"),
        inverseJoinColumns = @JoinColumn(name = "meal_id")
    )
    private List<Meal> meals;

    public void setMeals(List<Meal> meals) {
        this.meals = meals == null ? null : new ArrayList<>(meals);
    }

    public int getMealCount() {
        return meals != null ? meals.size() : 0;
    }
}
