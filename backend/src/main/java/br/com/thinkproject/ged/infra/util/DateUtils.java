package br.com.thinkproject.ged.infra.util;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Month;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.Locale;

public class DateUtils {

    private DateUtils() {
    }

    public static boolean isEqualOrAfter(LocalDate a, LocalDate b) {
        return a.compareTo(b) >= 0;
    }

    public static boolean isPresentOrFuture(LocalDate date) {
        return isEqualOrAfter(date, LocalDate.now());
    }

    public static boolean isPast(LocalDate date) {
        return date.isBefore(LocalDate.now());
    }

    public static String formatData(LocalDateTime data) {
        var day = data.getDayOfMonth();
        var month = abbreviateMonth(data.getMonth());
        var year = data.getYear();
        var hour = data.getHour();
        var minute = data.getMinute();
        return String.format("%d/%s/%d %02d:%02d", day, month, year, hour, minute);
    }

    public static String formatDataNoTime(LocalDateTime data) {
        var day = data.getDayOfMonth();
        var month = abbreviateMonth(data.getMonth());
        var year = data.getYear();
        return String.format("%d/%s/%d", day, month, year);
    }

    public static String formatData(LocalDate data) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        return formatter.format(data);
    }

    public static String abbreviateMonth(Month month) {
        var monthString = month.getDisplayName(TextStyle.SHORT, new Locale("pt", "BR"));
        monthString = monthString.replace(".", "").toLowerCase();
        return monthString;
    }

}
