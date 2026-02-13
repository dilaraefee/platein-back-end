package com.example.repository;

import com.example.model.WeeklyCalorieStat;
import com.example.model.WeeklyCalorieStatId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.util.List;
import java.util.Optional;

public interface WeeklyCalorieStatRepository extends JpaRepository<WeeklyCalorieStat, WeeklyCalorieStatId> {

    // Kullanıcının tüm haftalık istatistiklerini getir
    List<WeeklyCalorieStat> findByIdUserId(Integer userId);

    // Kullanıcının belirli bir gününe ait istatistiği getir
    Optional<WeeklyCalorieStat> findByIdUserIdAndIdDayOfWeek(Integer userId, DayOfWeek dayOfWeek);

    @Transactional
    @Modifying
    @Query("UPDATE WeeklyCalorieStat w SET w.dailyConsumedCalories = 0, w.dailyCalorieNeed = 0 WHERE w.id.dayOfWeek = :dayOfWeek")
    void resetWeeklyStats(@Param("dayOfWeek") DayOfWeek dayOfWeek);

}
