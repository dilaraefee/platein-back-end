package com.example.repository;

import com.example.model.DailyConsumedMealStats;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.Optional;

@Repository
public interface DailyConsumedMealStatsRepository extends JpaRepository<DailyConsumedMealStats, Integer> {

    Optional<DailyConsumedMealStats> findByUserIdAndDate(Integer userId, LocalDate date);

}