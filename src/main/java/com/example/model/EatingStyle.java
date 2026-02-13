package com.example.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum EatingStyle {
    
    EAT_EVERYTHING("I eat everything"),
    KETO("Keto"),
    VEGAN("Vegan"),
    VEGETARIAN("Vegetarian"),
    PESCATARIAN("Pescatarian"),
    OTHER("Other");

    private final String label;

    EatingStyle(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    // JsonCreator ile, frontend'den gelen string'i enum'a otomatik olarak eşliyoruz
    @JsonCreator
    public static EatingStyle fromLabel(String label) {
        for (EatingStyle style : EatingStyle.values()) {
            if (style.getLabel().equalsIgnoreCase(label)) {
                return style;
            }
        }
        throw new IllegalArgumentException("Unknown label: " + label);
    }

    // @JsonValue ile enum değerini JSON'a dönüştürürken, string karşılığını göndeririz
    @JsonValue
    public String toJson() {
        return this.label;
    }
}
