package com.example.model;

import java.math.BigDecimal;

//import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties({"mealType", "vitaminA", "vitaminB1", "vitaminB2", "vitaminB3", "vitaminB5", "vitaminB6", "vitaminB12", "vitaminC", "vitaminD", "vitaminE", "vitaminK", "calcium", "choline", "copper", "fluoride", "iron", "iodine", "magnesium", "manganese", "phosphorus", "potassium", "selenium", "sodium", "zinc", "folate", "folicAcid", "cholesterol", "caffeine", "alcohol", "saturatedFat"})
public class Meal {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer mealID;

    @Column(name = "meal_name", length = 100, nullable = false)
    private String mealName;

    @Column(nullable = false)
    private BigDecimal calories;

    @Column(nullable = false)
    private BigDecimal protein;

    @Column(nullable = false)
    private BigDecimal fat;

    @Column(nullable = false)
    private BigDecimal carbohydrates;

    private BigDecimal fiber;
    private BigDecimal sugar;

    @Column(name = "vitamin_a")
    private BigDecimal vitaminA;

    @Column(name = "vitamin_b1")
    private BigDecimal vitaminB1;

    @Column(name = "vitamin_b2")
    private BigDecimal vitaminB2;

    @Column(name = "vitamin_b3")
    private BigDecimal vitaminB3;

    @Column(name = "vitamin_b5")
    private BigDecimal vitaminB5;

    @Column(name = "vitamin_b6")
    private BigDecimal vitaminB6;

    @Column(name = "vitamin_b12")
    private BigDecimal vitaminB12;

    @Column(name = "vitamin_c")
    private BigDecimal vitaminC;

    @Column(name = "vitamin_d")
    private BigDecimal vitaminD;

    @Column(name = "vitamin_e")
    private BigDecimal vitaminE;

    @Column(name = "vitamin_k")
    private BigDecimal vitaminK;

    private BigDecimal calcium;
    private BigDecimal choline;
    private BigDecimal copper;
    private BigDecimal fluoride;
    private BigDecimal iron;
    private BigDecimal iodine;
    private BigDecimal magnesium;
    private BigDecimal manganese;
    private BigDecimal phosphorus;
    private BigDecimal potassium;
    private BigDecimal selenium;
    private BigDecimal sodium;
    private BigDecimal zinc;
    private BigDecimal folate;

    @Column(name = "folic_acid")
    private BigDecimal folicAcid;

    private BigDecimal cholesterol;
    private BigDecimal caffeine;
    private BigDecimal alcohol;

    @Column(name = "saturated_fat")
    private BigDecimal saturatedFat;

    @Column(name = "meal_type", length = 50)
    private String mealType;

    @Lob
    @Column(name = "default_image", columnDefinition = "MEDIUMBLOB")
    private byte[] defaultImage;

}
