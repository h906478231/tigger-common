package cn.tigger.ddd.demo.domain.account.model;

import java.util.Objects;
import java.util.regex.Pattern;

/**
 * 邮箱值对象
 * <p>不可变，含格式校验。允许为空（用 {@link #empty()} 创建）</p>
 */
public class Email {

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$");

    private final String value;

    private Email(String value) {
        this.value = value;
    }

    /**
     * 创建邮箱值对象，校验格式
     */
    public static Email of(String value) {
        if (value == null || value.trim().isEmpty()) {
            return empty();
        }
        if (!EMAIL_PATTERN.matcher(value).matches()) {
            throw new IllegalArgumentException("邮箱格式不正确");
        }
        return new Email(value);
    }

    /**
     * 创建空邮箱
     */
    public static Email empty() {
        return new Email(null);
    }

    public boolean isEmpty() {
        return value == null;
    }

    public String getValue() {
        return value;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Email email = (Email) o;
        return Objects.equals(value, email.value);
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }

    @Override
    public String toString() {
        return value == null ? "" : value;
    }
}
