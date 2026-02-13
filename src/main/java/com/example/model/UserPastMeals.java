package com.example.model;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "user_past_meals")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserPastMeals {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) 
    @Column(name = "user_mealid")
    private Integer userMealId; 

    @Column(name = "meal_name", length = 100, nullable = false)
    private String mealName;

    @Column(nullable = false)
    private BigDecimal calories;

    @ManyToOne
    @JoinColumn(name = "userid", nullable = false)
    private User user;  

    @OneToOne
    @JoinColumn(name = "meal_photoid")  
    private MealPhoto mealPhoto;

    @Column(name = "date_consumed", nullable = false)
    private LocalDate dateConsumed;
}
