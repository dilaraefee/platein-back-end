package com.example.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum DailyWaterIntake {
    
    ZERO_TO_FOUR_GLASSES("0-4 glasses"),
    FOUR_TO_SIX_GLASSES("4-6 glasses"),
    SIX_TO_EIGHT_GLASSES("6-8 glasses"),
    MORE_THAN_EIGHT_GLASSES("8+ glasses");

    private final String label;

    DailyWaterIntake(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    // JsonCreator ile frontend'den gelen string değeri enum'a dönüştürme
    @JsonCreator
    public static DailyWaterIntake fromLabel(String label) {
        for (DailyWaterIntake intake : DailyWaterIntake.values()) {
            if (intake.getLabel().equalsIgnoreCase(label)) {
                return intake;
            }
        }
        throw new IllegalArgumentException("Unknown label: " + label);
    }

    // @JsonValue ile enum değerini JSON'a dönüştürürken, string karşılığını döndürür
    @JsonValue
    public String toJson() {
        return this.label;
    }
}
