package com.example.service;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.transaction.annotation.Transactional;

import com.example.model.DailyConsumedMealStats;
import com.example.model.User;
import com.example.model.WeeklyCalorieStat;
import com.example.model.WeeklyCalorieStatId;
import com.example.repository.DailyConsumedMealStatsRepository;
import com.example.repository.UserRepository;
import com.example.repository.WeeklyCalorieStatRepository;



@Service
public class MyNutritionService {

    @Autowired
    private DailyConsumedMealStatsRepository statsRepository;

    @Autowired
    private WeeklyCalorieStatRepository weeklyCalStatRepo;

    @Autowired
    private UserRepository userRepository;

    public Map<String, Object> getDailyNutritionStats(Integer userId) {
        LocalDate today = LocalDate.now();
        Optional<DailyConsumedMealStats> optionalStats = statsRepository.findByUserIdAndDate(userId, today);

        Optional<User> optionalUser = userRepository.findById(userId);
        User user = optionalUser.get();

        if (optionalStats.isEmpty()) {
            return Map.of(
                "calories", 0.0,
                "nutrition", Collections.emptyList(),
                "day_of_week", today.getDayOfWeek().toString(),
                "weekly_calories", Collections.emptyList()
            );
        }

        DailyConsumedMealStats stats = optionalStats.get();

        // Update today's calories in the weekly stats
        updateCaloriesForToday(userId, stats.getCalories(), user.getDailyCaloriesNeeded(), today.getDayOfWeek());

        // Prepare the nutrition data
        List<Map<String, Object>> nutrition = new ArrayList<>();
        nutrition.add(Map.of("name", "Protein", "value", stats.getProtein()));
        nutrition.add(Map.of("name", "Fat", "value", stats.getFat()));
        nutrition.add(Map.of("name", "Carbohydrates", "value", stats.getCarbohydrates()));

        // Fetch the weekly calories for the user
        List<WeeklyCalorieStat> weeklyStats = weeklyCalStatRepo.findByIdUserId(userId);
        List<Map<String, Object>> weeklyCalories = new ArrayList<>();

        for (WeeklyCalorieStat weeklyStat : weeklyStats) {
            weeklyCalories.add(Map.of(
                "day_of_week", weeklyStat.getId().getDayOfWeek().toString(),
                "consumed_calories", weeklyStat.getDailyConsumedCalories(),
                "calorie_need", weeklyStat.getDailyCalorieNeed()
            ));
        }

       Map<String, Object> result = Map.of(
            "nutrition", nutrition,
            "weekly_calories", weeklyCalories
        );

        System.out.println("Daily Nutrition Stats: " + result);
        return result;
    }


    private void updateCaloriesForToday(Integer userId, Double consumedCalories, BigDecimal calorieNeed, DayOfWeek dayOfWeek) {
        WeeklyCalorieStatId id = new WeeklyCalorieStatId(userId, dayOfWeek);
        Optional<WeeklyCalorieStat> optionalWeeklyStat = weeklyCalStatRepo.findById(id);

        if (optionalWeeklyStat.isPresent()) {
            // Update the existing entry
            WeeklyCalorieStat weeklyStat = optionalWeeklyStat.get();
            weeklyStat.setDailyConsumedCalories(BigDecimal.valueOf(consumedCalories));  // Convert consumedCalories to BigDecimal
            weeklyStat.setDailyCalorieNeed(calorieNeed);
            weeklyCalStatRepo.save(weeklyStat);  // Save the updated data
        } else {
            // Add a new entry if it doesn't exist
            WeeklyCalorieStat stat = WeeklyCalorieStat.builder()
                    .id(id)
                    .dailyConsumedCalories(BigDecimal.valueOf(consumedCalories))  // Convert consumedCalories to BigDecimal
                    .dailyCalorieNeed(calorieNeed)
                    .build();
            weeklyCalStatRepo.save(stat);  // Save the new data
        }
    }

    public void initializeWeeklyStatsIfMissing(Integer userId) {
        for (DayOfWeek day : DayOfWeek.values()) {
            WeeklyCalorieStatId id = new WeeklyCalorieStatId(userId, day);
            if (!weeklyCalStatRepo.existsById(id)) {
                WeeklyCalorieStat stat = WeeklyCalorieStat.builder()
                    .id(id)
                    .dailyCalorieNeed(BigDecimal.ZERO)
                    .dailyConsumedCalories(BigDecimal.ZERO)
                    .build();
                weeklyCalStatRepo.save(stat);
            }
        }
    }

    // Reset operation will be performed at 00:00 on Monday
    @Scheduled(cron = "0 0 0 * * MON")  // This will run every Monday at 00:00
    @Transactional
    public void resetWeeklyCalorieStats() {
        for (DayOfWeek day : DayOfWeek.values()) {
            weeklyCalStatRepo.resetWeeklyStats(day);
        }
        System.out.println("Weekly calorie data reset.");
    }

    // Reset operation will be performed at 23:59 every day
    @Scheduled(cron = "0 59 23 * * *")  // This will run every day at 23:59
    @Transactional
    public void resetDailyConsumedStats() {
        // Reset daily statistics for all users
        
        List<DailyConsumedMealStats> statsList = statsRepository.findAll();

        for (DailyConsumedMealStats stats : statsList) {
            // Reset only calories, carbohydrates, fat, and protein
            stats.setCalories(0.0);
            stats.setCarbohydrates(0.0);
            stats.setFat(0.0);
            stats.setProtein(0.0);

            statsRepository.save(stats);
        }

        System.out.println("All users' daily data has been reset.");
    }


}
