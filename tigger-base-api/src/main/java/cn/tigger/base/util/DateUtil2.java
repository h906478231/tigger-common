package cn.tigger.base.util;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.exception.ExceptionUtils;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.Temporal;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * java8日期工具类
 *
 * @author tigger
 * 2022/12/15 9:58
 **/
@Slf4j
public class DateUtil2 {

    public static final String DATE_DEFAULT_PATTERN = "yyyy-MM-dd";
    public static final String DATE_TIME_DEFAULT_PATTERN = "yyyy-MM-dd HH:mm:ss";

    private static final Map<String, DateTimeFormatter> FORMATTER_MAP = new HashMap<String, DateTimeFormatter>() {{
        put("yyyy-MM-dd HH:mm:ss", DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        put("yyyy/MM/dd HH:mm:ss", DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm:ss"));

        put("yyyy-MM-dd HH:mm", DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
        put("yyyy/MM/dd HH:mm", DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm"));

        put("yyyy-MM-dd HH", DateTimeFormatter.ofPattern("yyyy-MM-dd HH"));
        put("yyyy/MM/dd HH", DateTimeFormatter.ofPattern("yyyy/MM/dd HH"));

        put("yyyy-MM-dd", DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        put("yyyy/MM/dd", DateTimeFormatter.ofPattern("yyyy/MM/dd"));
    }};

    public static Optional<LocalDate> parseDate(String dateStr) {
        return parseDate(dateStr, DATE_DEFAULT_PATTERN);
    }

    public static Optional<LocalDate> parseDate(String dateStr, String pattern) {
        if (StringUtils.isBlank(dateStr)) {
            return Optional.empty();
        }
        LocalDate parse;
        try {
            parse = LocalDate.parse(dateStr, FORMATTER_MAP.getOrDefault(pattern, DateTimeFormatter.ofPattern(DATE_DEFAULT_PATTERN)));
        } catch (Exception e) {
            log.error("解析时间异常, e: {}", ExceptionUtils.getMessage(e));
            return Optional.empty();
        }
        return Optional.of(parse);
    }

    public static Optional<LocalDateTime> parseDateTime(String dateStr) {
        return parseDateTime(dateStr, DATE_TIME_DEFAULT_PATTERN);
    }

    public static Optional<LocalDateTime> parseDateTime(String dateStr, String pattern) {
        if (StringUtils.isBlank(dateStr)) {
            return Optional.empty();
        }
        LocalDateTime parse;
        try {
            parse = LocalDateTime.parse(dateStr, FORMATTER_MAP.getOrDefault(pattern, DateTimeFormatter.ofPattern(DATE_TIME_DEFAULT_PATTERN)));
        } catch (Exception e) {
            log.error("解析时间异常, e: {}", ExceptionUtils.getMessage(e));
            return Optional.empty();
        }
        return Optional.of(parse);
    }


    /*
        format
    * */
    public static Optional<String> formatDate(LocalDate localDate) {
        return formatDate(localDate, DATE_DEFAULT_PATTERN);
    }

    public static Optional<String> formatDate(LocalDate localDate, String pattern) {
        if (localDate == null) {
            return Optional.empty();
        }
        String format;
        try {
            format = localDate.format(FORMATTER_MAP.getOrDefault(pattern, DateTimeFormatter.ofPattern(DATE_DEFAULT_PATTERN)));
        } catch (Exception e) {
            log.error("格式化时间异常, e: {}", ExceptionUtils.getMessage(e));
            return Optional.empty();
        }
        return Optional.of(format);
    }

    public static Optional<String> formatDateTime(LocalDateTime localDateTime) {
        return formatDateTime(localDateTime, DATE_TIME_DEFAULT_PATTERN);
    }

    public static Optional<String> formatDateTime(LocalDateTime localDateTime, String pattern) {
        if (localDateTime == null) {
            return Optional.empty();
        }
        String format;
        try {
            format = localDateTime.format(FORMATTER_MAP.getOrDefault(pattern, DateTimeFormatter.ofPattern(DATE_TIME_DEFAULT_PATTERN)));
        } catch (Exception e) {
            log.error("格式化时间异常, e: {}", ExceptionUtils.getMessage(e));
            return Optional.empty();
        }
        return Optional.of(format);
    }

    public static Optional<Long> getBetweenDate(Temporal t1, Temporal t2) {
        if (t1 == null || t2 == null) {
            return Optional.empty();
        }
        long dayCnt = Duration.between(t1, t2).toDays();
        if (dayCnt < 0) {
            dayCnt *= -1;
        }
        return Optional.of(dayCnt);
    }


    public static void main(String[] args) {
        System.out.println("parseDateTime(\"2022-12-15\") = " + parseDate("2022-12-15"));
        System.out.println("parseDateTime(\"2022-12-15\") = " + parseDate("2022-12-15", "yyyy-MM-dd"));
        System.out.println("parseDateTime(\"2022-12-15\") = " + parseDate("2022/12/15", "yyyy/MM/dd"));
        System.out.println();
        System.out.println("parseDateTime(\"2022-12-15\") = " + parseDateTime("2022-12-15 12:12:12"));
        System.out.println("parseDateTime(\"2022-12-15\") = " + parseDateTime("2022-12-15 12:12:12", "yyyy-MM-dd HH:mm:ss"));
        System.out.println("parseDateTime(\"2022-12-15\") = " + parseDateTime("2022-12-15 12:12", "yyyy-MM-dd HH:mm"));
        System.out.println("parseDateTime(\"2022-12-15\") = " + parseDateTime("2022-12-15 12", "yyyy-MM-dd HH"));
        System.out.println();
        System.out.println("parseDateTime(\"2022-12-15\") = " + parseDateTime("2022/12/15 12:12:12", "yyyy/MM/dd HH:mm:ss"));
        System.out.println("parseDateTime(\"2022-12-15\") = " + parseDateTime("2022/12/15 12:12", "yyyy/MM/dd HH:mm"));
        System.out.println("parseDateTime(\"2022-12-15\") = " + parseDateTime("2022/12/15 12", "yyyy/MM/dd HH"));
        System.out.println();
        System.out.println();
        System.out.println("formatDate(\"2022-12-15\") = " + formatDate(LocalDate.now()));
        System.out.println("formatDate(\"2022-12-15\") = " + formatDate(LocalDate.now(), "yyyy-MM-dd"));
        System.out.println("formatDate(\"2022-12-15\") = " + formatDate(LocalDate.now(), "yyyy/MM/dd"));
        System.out.println();
        System.out.println("formatDateTime(\"2022-12-15\") = " + formatDateTime(LocalDateTime.now()));
        System.out.println("formatDateTime(\"2022-12-15\") = " + formatDateTime(LocalDateTime.now(), "yyyy-MM-dd HH:mm:ss"));
        System.out.println("formatDateTime(\"2022-12-15\") = " + formatDateTime(LocalDateTime.now(), "yyyy/MM/dd HH:mm:ss"));
        System.out.println("formatDateTime(\"2022-12-15\") = " + formatDateTime(LocalDateTime.now(), "yyyy/MM/dd HH:mm"));
        System.out.println("formatDateTime(\"2022-12-15\") = " + formatDateTime(LocalDateTime.now(), "yyyy-MM-dd HH:mm"));
        System.out.println("formatDateTime(\"2022-12-15\") = " + formatDateTime(LocalDateTime.now(), "yyyy-MM-dd HH"));
        System.out.println("formatDateTime(\"2022-12-15\") = " + formatDateTime(LocalDateTime.now(), "yyyy/MM/dd HH"));

        Optional<LocalDateTime> localDateTime1 = parseDateTime("2022/12/18 12", "yyyy/MM/dd HH");
        Optional<LocalDateTime> localDateTime2 = parseDateTime("2022/12/15 13", "yyyy/MM/dd HH");
        System.out.println("getBetweenDate(localDateTime1.get(),localDateTime2.get()) = " + getBetweenDate(localDateTime1.get(), localDateTime2.get()));

    }


}
