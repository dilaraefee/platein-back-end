package com.example.model;

import java.io.Serializable;
import java.time.DayOfWeek;
import java.util.Objects;
import jakarta.persistence.*;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Embeddable
public class WeeklyCalorieStatId implements Serializable {

    @Column(name = "user_id", nullable = false)
    private Integer userId;

    @Enumerated(EnumType.STRING)
    @Column(name = "day_of_week", nullable = false)
    private DayOfWeek dayOfWeek;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof WeeklyCalorieStatId that)) return false;
        return Objects.equals(userId, that.userId) && dayOfWeek == that.dayOfWeek;
    }

    @Override
    public int hashCode() {
        return Objects.hash(userId, dayOfWeek);
    }
}
