package com.example.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import com.example.model.Meal;

public interface MealRepository extends JpaRepository<Meal, Integer> {
    Optional<Meal> findByMealName(String mealName);
    List<Meal> findByMealNameIn(List<String> mealNames);

}