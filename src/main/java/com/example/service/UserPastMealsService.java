package com.example.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.dto.UserPastMealDTO;
import com.example.model.DailyConsumedMealStats;
import com.example.model.Meal;
import com.example.model.MealPhoto;
import com.example.model.MealSaveStatus;
import com.example.model.User;
import com.example.model.UserPastMeals;
import com.example.repository.DailyConsumedMealStatsRepository;
import com.example.repository.MealPhotoRepository;
import com.example.repository.MealRepository;
import com.example.repository.UserPastMealsRepository;
import com.example.repository.UserRepository;

@Service
public class UserPastMealsService {

        @Autowired
        private UserPastMealsRepository userPastMealsRepository;

    @Autowired
    private MealPhotoRepository mealPhotoRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private MealRepository mealRepository;

    @Autowired
    private DailyConsumedMealStatsRepository dailyConsumedMealStatsRepository;

    public MealSaveResponse createUserPastMeal(Integer mealId, Integer photoId, Integer userID) {
        try {
            Meal meal = mealRepository.findById(mealId).orElse(null);
            if (meal == null) return new MealSaveResponse(MealSaveStatus.MEAL_NOT_FOUND);

            User user = userRepository.findById(userID).orElse(null);
            if (user == null) return new MealSaveResponse(MealSaveStatus.USER_NOT_FOUND);

            boolean alreadyEatenToday = userPastMealsRepository.existsByUserAndMealNameAndDateConsumed(
                user, meal.getMealName(), LocalDate.now());
            if (alreadyEatenToday) return new MealSaveResponse(MealSaveStatus.ALREADY_CONSUMED_TODAY);

            MealPhoto mealPhoto = mealPhotoRepository.findById(photoId).orElse(null);
            if (mealPhoto == null) return new MealSaveResponse(MealSaveStatus.PHOTO_NOT_FOUND);

            UserPastMeals userPastMeal = new UserPastMeals();
            userPastMeal.setMealName(meal.getMealName());
            userPastMeal.setCalories(meal.getCalories()); 
            userPastMeal.setMealPhoto(mealPhoto);
            userPastMeal.setUser(user);
            userPastMeal.setDateConsumed(LocalDate.now());

            UserPastMeals saved = userPastMealsRepository.save(userPastMeal);

            return new MealSaveResponse(MealSaveStatus.SUCCESS, saved, meal);

        } catch (Exception e) {
            e.printStackTrace();
            return new MealSaveResponse(MealSaveStatus.ERROR);
        }
    }


    
    public void updateDailyConsumedMealStatsForUser(Integer userId) {
        
        LocalDate today = LocalDate.now();

        // 1. Kullanıcının bugün yediği yemekleri çek
        List<UserPastMeals> todayMeals = userPastMealsRepository.findByUser_UserIDAndDateConsumed(userId, today);

        /* if (todayMeals.isEmpty()) {
            resetDailyConsumedMealStats(userId, today);
            return;
        } */

        // 2. Bugün yenen yemek isimlerini (distinct) al
        List<String> mealNames = todayMeals.stream()
                .map(UserPastMeals::getMealName)
                .distinct()
                .collect(Collectors.toList());

        // 3. Toplu olarak Meal nesnelerini çek
        List<Meal> meals = mealRepository.findByMealNameIn(mealNames);

        // 4. Besin değerlerini topla (BigDecimal -> double çevirerek)
        double totalCalories = meals.stream()
            .map(Meal::getCalories)
            .filter(Objects::nonNull)
            .mapToDouble(BigDecimal::doubleValue)
            .sum();

        double totalProtein = meals.stream()
            .map(Meal::getProtein)
            .filter(Objects::nonNull)
            .mapToDouble(BigDecimal::doubleValue)
            .sum();

        double totalCarbohydrates = meals.stream()
            .map(Meal::getCarbohydrates)
            .filter(Objects::nonNull)
            .mapToDouble(BigDecimal::doubleValue)
            .sum();

        double totalFat = meals.stream()
            .map(Meal::getFat)
            .filter(Objects::nonNull)
            .mapToDouble(BigDecimal::doubleValue)
            .sum();

        // 5. Günlük kayıt varsa çek, yoksa oluştur
        DailyConsumedMealStats stats = dailyConsumedMealStatsRepository
                .findByUserIdAndDate(userId, today)
                .orElse(DailyConsumedMealStats.builder()
                        .userId(userId)
                        .date(today)
                        .calories(0.0)
                        .carbohydrates(0.0)
                        .fat(0.0)
                        .protein(0.0)
                        .build());

        // 6. Güncel değerleri set et
        stats.setCalories(totalCalories);
        stats.setProtein(totalProtein);
        stats.setCarbohydrates(totalCarbohydrates);
        stats.setFat(totalFat);

        // 7. Kaydet
        dailyConsumedMealStatsRepository.save(stats);
    }
    
    /* private void resetDailyConsumedMealStats(Integer userId, LocalDate date) {
        DailyConsumedMealStats stats = dailyConsumedMealStatsRepository
            .findByUserIdAndDate(userId, date)
            .orElse(DailyConsumedMealStats.builder()
                .userId(userId)
                .date(date)
                .build());
    
        stats.setCalories(0.0);
        stats.setCarbohydrates(0.0);
        stats.setFat(0.0);
        stats.setProtein(0.0);
    
        dailyConsumedMealStatsRepository.save(stats);
    } */

    public List<UserPastMealDTO> getUserPastMeal(Integer userID) {
        LocalDate today = LocalDate.now();
        List<UserPastMeals> pastMeals = userPastMealsRepository.findByUser_UserIDAndDateConsumed(userID, today);

        return pastMeals.stream()
                .map(meal -> UserPastMealDTO.builder()
                        .mealName(meal.getMealName())
                        .photoData(meal.getMealPhoto() != null ? meal.getMealPhoto().getData() : null)
                        .calories(meal.getCalories())
                        .build())
                .collect(Collectors.toList());
    }

    public boolean deleteUserMealByName(Integer userId, String mealName) {

    System.out.println("User with id: " + userId + " is trying to delete meal with name: " + mealName);

        List<UserPastMeals> todaysMeals = userPastMealsRepository
            .findByUser_UserIDAndDateConsumed(userId, LocalDate.now());

        Optional<UserPastMeals> mealToDelete = todaysMeals.stream()
            .filter(meal -> meal.getMealName().equalsIgnoreCase(mealName))
            .findFirst();

        if (mealToDelete.isPresent()) {
            userPastMealsRepository.delete(mealToDelete.get());
            return true;
        }

        return false;
    }

    public class MealSaveResponse {
        private MealSaveStatus status;
        private UserPastMeals savedMeal;
        private Meal meal; 

        public MealSaveResponse(MealSaveStatus status) {
            this.status = status;
        }
    
        public MealSaveResponse(MealSaveStatus status, UserPastMeals savedMeal) {
            this.status = status;
            this.savedMeal = savedMeal;
        }
    
        public MealSaveResponse(MealSaveStatus status, UserPastMeals savedMeal, Meal meal) {
            this.status = status;
            this.savedMeal = savedMeal;
            this.meal = meal;
        }
    
        public MealSaveStatus getStatus() {
            return status;
        }
    
        public UserPastMeals getSavedMeal() {
            return savedMeal;
        }
    
        public Meal getMeal() {
            return meal;
        }
    }

}
