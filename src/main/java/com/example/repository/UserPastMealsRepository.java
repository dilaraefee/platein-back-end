package com.example.repository;

import com.example.model.User;
import com.example.model.UserPastMeals;

import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserPastMealsRepository extends JpaRepository<UserPastMeals, Integer> {

    List<UserPastMeals> findByUser_UserID(Integer userID);
    List<UserPastMeals> findByMealName(String mealName);
    List<UserPastMeals> findByUser_UserIDAndDateConsumed(Integer userId, LocalDate date);
    boolean existsByUserAndMealNameAndDateConsumed(User user, String mealName, LocalDate dateConsumed);


}
