package com.example.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum DailyMeals {

    ONE("1"),
    TWO("2"),
    THREE("3"),
    FOUR_OR_MORE("4+");

    private final String label;

    DailyMeals(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    @JsonCreator
    public static DailyMeals fromLabel(String label) {
        for (DailyMeals meal : DailyMeals.values()) {
            if (meal.getLabel().equalsIgnoreCase(label)) {
                return meal;
            }
        }
        throw new IllegalArgumentException("Unknown label: " + label);
    }

    @JsonValue
    public String toJson() {
        return this.label;
    }
}
