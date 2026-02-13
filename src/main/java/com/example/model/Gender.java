package com.example.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum Gender {
    MALE("Male"),
    FEMALE("Female");

    private final String genderValue;

    // Constructor to associate each enum constant with a string value
    Gender(String genderValue) {
        this.genderValue = genderValue;
    }

    // @JsonCreator to create the enum from the string value
    @JsonCreator
    public static Gender fromString(String value) {
        if (value != null) {
            for (Gender gender : Gender.values()) {
                if (gender.genderValue.equalsIgnoreCase(value)) {
                    return gender;
                }
            }
        }
        throw new IllegalArgumentException("Unknown gender: " + value); // Handle invalid input
    }


    @JsonValue
    public String toJson() {
        return this.genderValue;
    }
}

