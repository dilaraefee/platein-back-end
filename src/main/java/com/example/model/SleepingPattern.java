package com.example.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum SleepingPattern {
    
    LESS_THAN_5_HOURS("-5hours"),
    BETWEEN_5_AND_6_HOURS("5-6 hours"),
    BETWEEN_7_AND_8_HOURS("7-8 hours"),
    MORE_THAN_8_HOURS("+8hours");

    private final String label;

    SleepingPattern(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    // JsonCreator ile frontend'den gelen string değeri enum'a dönüştürme
    @JsonCreator
    public static SleepingPattern fromLabel(String label) {
        for (SleepingPattern pattern : SleepingPattern.values()) {
            if (pattern.getLabel().equalsIgnoreCase(label)) {
                return pattern;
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
