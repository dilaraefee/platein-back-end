package com.example.repository;

//import java.time.LocalDate;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.model.DailyMealPlan;
import com.example.model.User;

public interface DailyMealPlanRepository extends JpaRepository<DailyMealPlan, Long> {

    Optional<DailyMealPlan> findByUser(User user);

    //boolean existsByUserAndMeals_MealNameAndPlanDate(User user, String mealName, LocalDate planDate);
}

