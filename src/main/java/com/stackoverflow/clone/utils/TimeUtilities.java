package com.stackoverflow.clone.utils;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.Period;

public class TimeUtilities {

    public static String lastSeenLabel(LocalDateTime dateTime) {
        if (dateTime == null) {
            return "never";
        }
        return timeAgo(dateTime);
    }

    public static String timeAgo(LocalDateTime dateTime) {
        if (dateTime == null) {
            return "";
        }
        LocalDateTime now = LocalDateTime.now();

        Period period = Period.between(dateTime.toLocalDate(), now.toLocalDate());
        Duration duration = Duration.between(dateTime, now);

        if (period.getYears() > 0) {
            return period.getYears() + " years, " + period.getMonths() + " months ago";
        } else if (period.getMonths() > 0) {
            return period.getMonths() + " months ago";
        } else if (period.getDays() > 0) {
            return period.getDays() + " days ago";
        } else if (duration.toHours() > 0) {
            return duration.toHours() + " hours ago";
        } else if (duration.toMinutes() > 0) {
            return duration.toMinutes() + " mins ago";
        } else {
            return "just now";
        }
    }
}
