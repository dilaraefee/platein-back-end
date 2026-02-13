package com.example.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.Optional;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.model.DailyMealPlan;

import com.example.model.EatingStyle;
import com.example.model.Meal;
import com.example.model.Menu;
import com.example.model.SleepingPattern;
import com.example.model.User;
import com.example.model.UserPastMeals;
import com.example.repository.DailyMealPlanRepository;
import com.example.repository.MealRepository;
import com.example.repository.UserPastMealsRepository;

@Service
public class MealSuggestionService {

    @Autowired
    private MealRepository mealRepository;

    @Autowired
    private DailyMealPlanRepository dailyMealPlanRepository;

    @Autowired
    private UserPastMealsRepository userPastMealRepository;
    
    // Checks if a daily meal plan already exists for the specified user.
    // If no plan is found, a new meal plan is created (without updating existing plans).
    // The method uses `suggestMeals(user)` to generate a list of suitable meals based on the user's preferences, diet, and health conditions.
    // After selecting meals based on the user's specified daily meal count, the total nutritional values (calories, carbs, fat, protein) are calculated and saved to the database along with the user's information.
    // The method then returns the saved (or updated) daily meal plan for the user.
    public DailyMealPlan createOrUpdateDailyMealPlanForUser(User user) {
    DailyMealPlan dailyMealPlan = dailyMealPlanRepository.findByUser(user)
        .orElse(DailyMealPlan.builder()
                .user(user)
                .build());

    boolean allMenusFilled = dailyMealPlan.getMenus() != null && 
        !dailyMealPlan.getMenus().isEmpty() && 
        dailyMealPlan.getMenus().stream()
            .allMatch(menu -> menu.getMeals() != null && !menu.getMeals().isEmpty());

    if (allMenusFilled) {
        System.out.println("All menus are already filled for user: " + user.getUserID());
        return dailyMealPlan;
    }

    if (dailyMealPlan.getMenus().isEmpty()) {
        for (int i = 0; i < user.getDailyMeals(); i++) {
            Menu menu = new Menu();
            menu.setDailyMealPlan(dailyMealPlan);
            menu.setMeals(new ArrayList<>());
            dailyMealPlan.getMenus().add(menu);
        }
    }

    List<Meal> suitableMeals = suggestMeals(user);
    int mealsPerDay = user.getDailyMeals();
    int caloriesPerMenu = user.getDailyCaloriesNeeded()
                            .divide(BigDecimal.valueOf(mealsPerDay), 0, RoundingMode.HALF_UP)
                            .intValue();

    List<Menu> menus = dailyMealPlan.getMenus();

    // Set to keep track of used meal IDs (not meal objects)
    Set<Integer> usedMealIds = new HashSet<>();

    Collections.shuffle(suitableMeals); // Rastgele çeşitlilik için

    for (int i = 0; i < mealsPerDay; i++) {
        int accumulatedCalories = 0;
        List<Meal> currentMenuMeals = new ArrayList<>();

        for (Meal meal : suitableMeals) {
            Integer mealId = meal.getMealID();
            if (usedMealIds.contains(mealId)) continue;

            int mealCalories = meal.getCalories().intValue();
            if (accumulatedCalories + mealCalories <= caloriesPerMenu + 100 && currentMenuMeals.size() < 5) {
                currentMenuMeals.add(meal);
                usedMealIds.add(mealId);
                accumulatedCalories += mealCalories;
            }

            if (accumulatedCalories >= caloriesPerMenu - 100) break;
        }

        if (!currentMenuMeals.isEmpty()) {
            menus.get(i).setMeals(currentMenuMeals);
        }
    }

    dailyMealPlan.setPlanDate(LocalDate.now());
    dailyMealPlan.calculateTotals();

    return dailyMealPlanRepository.save(dailyMealPlan);
}


   public void generateDailyPlanForUser(User user) {
        // Check if the user already has a daily meal plan
        Optional<DailyMealPlan> optionalDailyPlan = dailyMealPlanRepository.findByUser(user);

        if (!optionalDailyPlan.isPresent()) {
            // If no plan exists, create a new daily meal plan
            DailyMealPlan newDailyMealPlan = new DailyMealPlan();
            newDailyMealPlan.setUser(user); // Associate the user with the meal plan
            newDailyMealPlan.setMenus(new ArrayList<>()); // Initialize the menu list

            // Create an empty list to hold the menus
            List<Menu> menus = new ArrayList<>();

            // Get the number of daily meals from the user
            int dailyMeals = user.getDailyMeals();

            // Create empty menus (meals will be added later)
            for (int i = 0; i < dailyMeals; i++) {
                Menu menu = new Menu();
                menu.setDailyMealPlan(newDailyMealPlan); // Link the menu to the meal plan
                menus.add(menu); // Add the menu to the list
            }

            // Set the menus to the daily meal plan
            newDailyMealPlan.setMenus(menus);

            // Save the newly created daily meal plan
            dailyMealPlanRepository.save(newDailyMealPlan);
        }
    }

    @Scheduled(cron = "0 59 23 * * *") 
    @Transactional
    public void clearAllDailyMealPlans() {
        List<DailyMealPlan> mealPlans = dailyMealPlanRepository.findAll();

        for (DailyMealPlan plan : mealPlans) {

            if (plan.getMenus() != null) {
                for (Menu menu : plan.getMenus()) {
                    if (menu.getMeals() != null) {
                        menu.getMeals().clear();
                    }
                }
            }

            plan.setTotalCalories(BigDecimal.ZERO);
            plan.setTotalProtein(BigDecimal.ZERO);
            plan.setTotalCarbs(BigDecimal.ZERO);
            plan.setTotalFat(BigDecimal.ZERO);

            dailyMealPlanRepository.save(plan);
        }

        System.out.println("Tüm daily meal plan'ler sıfırlandı.");
    }


    //Meal filter/Meal selection for user 
    //--------------------------------------------------------------------------------------------

    public List<Meal> suggestMeals(User user) {

        int dailyCalories = user.getDailyCaloriesNeeded().intValue();
        int mealsPerDay = user.getDailyMeals();
        int caloriesPerMeal = dailyCalories / mealsPerDay;

        System.out.println("User's daily calorie requirement: " + dailyCalories);
        System.out.println("Number of meals per day: " + mealsPerDay);
        System.out.println("Calorie target per meal: " + caloriesPerMeal);

        List<Meal> allMeals = mealRepository.findAll();
        System.out.println("Total number of meals: " + allMeals.size());

        List<Meal> mealsAfterEatingStyle = filterByEatingStyle(allMeals, user.getEatingStyle());
        List<Meal> mealsAfterHealthConditions = filterByHealthConditions(mealsAfterEatingStyle, user);
        List<Meal> mealsAfterLifestyle = filterByLifestyle(mealsAfterHealthConditions, user);
        List<Meal> mealsAfterCalorieRange = filterByCalorieRange(mealsAfterLifestyle, caloriesPerMeal);
        List<Meal> suitableMeals = filterByPastMeals(mealsAfterCalorieRange, user);

        Collections.shuffle(suitableMeals);

        System.out.println("Remaining meals after past meal check: " + suitableMeals.size());
        suitableMeals.forEach(m -> System.out.println(m.getMealName() + " - Calories: " + m.getCalories()));

        return suitableMeals;
    }

    private List<Meal> filterByEatingStyle(List<Meal> allMeals, EatingStyle userEatingStyle) {
        if (userEatingStyle == EatingStyle.EAT_EVERYTHING) {
            System.out.println("EatingStyle filter: all meals accepted (" + allMeals.size() + ")");
            allMeals.forEach(meal -> System.out.println(meal.getMealName() + " - Type: " + meal.getMealType()));
            return allMeals;
        }

        String desiredMealType = userEatingStyle.name();

        List<Meal> filtered = allMeals.stream()
                .filter(meal -> meal.getMealType() != null && meal.getMealType().equalsIgnoreCase(desiredMealType))
                .collect(Collectors.toList());

        System.out.println("Meals after EatingStyle filter: " + filtered.size());
        filtered.forEach(meal -> System.out.println(meal.getMealName() + " - Type: " + meal.getMealType()));
        return filtered;
    }

    private List<Meal> filterByHealthConditions(List<Meal> meals, User user) {
        List<Meal> filtered = meals.stream()
            .filter(meal -> {
                if (user.isDiabetes() && meal.getSugar().compareTo(new BigDecimal("10")) > 0) {
                    return false;
                }
                if (user.isHighCholesterol() && meal.getFat().compareTo(new BigDecimal("20")) > 0) {
                    return false;
                }
                if (user.isHypertension() && meal.getSodium().compareTo(new BigDecimal("300")) > 0) {
                    return false;
                }
                if (user.isOsteoporosis() && meal.getCalcium().compareTo(new BigDecimal("100")) < 0) {
                    return false;
                }
                if (user.isAnemia() && meal.getIron().compareTo(new BigDecimal("5")) < 0) {
                    return false;
                }
                return true;
            })
            .collect(Collectors.toList());

        System.out.println("Meals after health condition filter: " + filtered.size());
        filtered.forEach(meal -> System.out.println(meal.getMealName() + " - Sugar: " + meal.getSugar() + ", Fat: " + meal.getFat() + ", Sodium: " + meal.getSodium()));
        return filtered;
    }

    private List<Meal> filterByLifestyle(List<Meal> meals, User user) {
        SleepingPattern sleepingPattern = user.getSleepingPattern();
        Integer waterIntake = user.getWaterintake();

        List<Meal> filtered = meals.stream()
            .filter(meal -> isSuitableForSleepPattern(meal, sleepingPattern))
            .filter(meal -> isSuitableForWaterIntake(meal, waterIntake))
            .collect(Collectors.toList());

        System.out.println("Meals after lifestyle filter: " + filtered.size());
        filtered.forEach(meal -> System.out.println(meal.getMealName() + " - Sugar: " + meal.getSugar() + ", Fat: " + meal.getFat() + ", Sodium: " + meal.getSodium() + ", Protein: " + meal.getProtein() + ", Fiber: " + meal.getFiber()));

        return filtered;
    }

    private boolean isSuitableForSleepPattern(Meal meal, SleepingPattern pattern) {
        switch (pattern) {
            case LESS_THAN_5_HOURS:
                // Should be high in B vitamins and magnesium
                return (meal.getVitaminB1().compareTo(new BigDecimal("0.5")) > 0 ||
                        meal.getMagnesium().compareTo(new BigDecimal("50")) > 0);
            case MORE_THAN_8_HOURS:
                // Should be low in sugar
                return meal.getSugar().compareTo(new BigDecimal("10")) < 0;
            default:
                return true; // No filtering in other cases
        }
    }

    private boolean isSuitableForWaterIntake(Meal meal, Integer waterIntake) {
        if (waterIntake == 4) {
            // Should be low in sodium, fiber can be high
            return meal.getSodium().compareTo(new BigDecimal("200")) < 0 &&
                (meal.getFiber() == null || meal.getFiber().compareTo(new BigDecimal("2")) > 0);
        } else if (waterIntake == 5) {
            // Moderate protein and fiber
            return meal.getProtein().compareTo(new BigDecimal("5")) > 0 ||
                (meal.getFiber() != null && meal.getFiber().compareTo(new BigDecimal("3")) > 0);
        } else if (waterIntake == 6) {
            // Higher protein
            return meal.getProtein().compareTo(new BigDecimal("7")) > 0 ||
                (meal.getFiber() != null && meal.getFiber().compareTo(new BigDecimal("3")) > 0);
        } else if (waterIntake == 7) {
            // High protein and fiber preferred
            return meal.getProtein().compareTo(new BigDecimal("10")) > 0 ||
                (meal.getFiber() != null && meal.getFiber().compareTo(new BigDecimal("4")) > 0);
        } else if (waterIntake == 8) {
            // More protein and fiber
            return meal.getProtein().compareTo(new BigDecimal("12")) > 0 ||
                (meal.getFiber() != null && meal.getFiber().compareTo(new BigDecimal("5")) > 0);
        }
        return true;  // Acceptable if value is invalid (e.g., null)
    }

    private List<Meal> filterByCalorieRange(List<Meal> meals, int caloriesPerMeal) {
        int upperBound = caloriesPerMeal + 100;  // Only upper bound is considered

        System.out.println("Calorie range filter upper bound: " + upperBound);

        List<Meal> filtered = meals.stream()
            .filter(meal -> {
                int mealCalories = meal.getCalories().intValue();
                System.out.println("Checking: " + meal.getMealName() + " - Calories: " + meal.getCalories());

                if (mealCalories > upperBound) {
                    System.out.println("Excluded (out of calorie range): " + meal.getMealName() + " - Calories: " + mealCalories);
                    return false;
                }
                return true;
            })
            .collect(Collectors.toList());

        System.out.println("Meals after calorie range filter: " + filtered.size());
        filtered.forEach(meal -> System.out.println(meal.getMealName() + " - Calories: " + meal.getCalories()));
        return filtered;
    }

    /// Retrieves all past meals consumed by the user, along with their consumption date (stored in UserPastMeals).
    // If a meal has already been consumed by the user and is suggested again for the current meal plan,
    // the following checks are applied:
    // 1. At least 2 days must have passed since the meal was last consumed.
    // 2. The same meal cannot be suggested more than 2 times within the last 7 days.
    // The method returns a filtered list of meals that pass these checks.
    // not checked !!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!! 
    private List<Meal> filterByPastMeals(List<Meal> meals, User user) {
        LocalDate today = LocalDate.now();
        LocalDate sevenDaysAgo = today.minusDays(7);

        List<UserPastMeals> pastMeals = userPastMealRepository.findByUser_UserID(user.getUserID());

        // Count meals eaten in the last 7 days
        Map<String, Long> mealCountInLast7Days = pastMeals.stream()
            .filter(pastMeal -> !pastMeal.getDateConsumed().isBefore(sevenDaysAgo))
            .collect(Collectors.groupingBy(
                UserPastMeals::getMealName,
                Collectors.counting()
            ));

        // Find last consumed date of each meal (or LocalDate.MIN if never consumed)
        Map<String, LocalDate> lastConsumedDateByMeal = pastMeals.stream()
            .collect(Collectors.groupingBy(
                UserPastMeals::getMealName,
                Collectors.collectingAndThen(
                    Collectors.maxBy(Comparator.comparing(UserPastMeals::getDateConsumed)),
                    opt -> opt.map(UserPastMeals::getDateConsumed).orElse(LocalDate.MIN)
                )
            ));

        List<Meal> filteredMeals = meals.stream()
            .filter(meal -> {
                Long count = mealCountInLast7Days.getOrDefault(meal.getMealName(), 0L);
                LocalDate lastConsumed = lastConsumedDateByMeal.getOrDefault(meal.getMealName(), LocalDate.MIN);
                long daysSinceLastConsumed = ChronoUnit.DAYS.between(lastConsumed, today);

                // Should be consumed less than 2 times in the last 7 days AND last consumed at least 2 days ago
                return count < 2 && daysSinceLastConsumed >= 2;
            })
            .collect(Collectors.toList());

        System.out.println("Meals that were eaten less than twice in the last 7 days and at least 2 days ago: " + filteredMeals.size());
        filteredMeals.forEach(m -> System.out.println(m.getMealName()));

        return filteredMeals;
    }
}