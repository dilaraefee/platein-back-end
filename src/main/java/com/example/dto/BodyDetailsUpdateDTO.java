package com.example.dto;

import java.math.BigDecimal;

import com.example.model.EatingStyle;
import com.example.model.Gender;
import com.example.model.SleepingPattern;

import lombok.Data;

@Data
public class BodyDetailsUpdateDTO {
    private Gender gender;
    private Integer age;
    private BigDecimal currentweight;
    private BigDecimal height;
    private BigDecimal goalweight;
    private Integer dailyMeals;
    private SleepingPattern sleepingPattern;
    private Integer waterintake;
    private EatingStyle eatingStyle;
    private BigDecimal activityLevel;

    private boolean noHealthIssues;
    private boolean diabetes;
    private boolean highCholesterol;
    private boolean hypertension;
    private boolean osteoporosis;
    private boolean anemia;
}

