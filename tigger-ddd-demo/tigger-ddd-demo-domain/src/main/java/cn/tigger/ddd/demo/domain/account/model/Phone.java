package cn.tigger.ddd.demo.domain.account.model;

import java.util.Objects;
import java.util.regex.Pattern;

/**
 * 手机号值对象
 * <p>不可变，含格式校验。允许为空（用 {@link #empty()} 创建）</p>
 */
public class Phone {

    private static final Pattern PHONE_PATTERN =
            Pattern.compile("^1[3-9]\\d{9}$");

    private final String value;

    private Phone(String value) {
        this.value = value;
    }

    /**
     * 创建手机号值对象，校验格式
     */
    public static Phone of(String value) {
        if (value == null || value.trim().isEmpty()) {
            return empty();
        }
        if (!PHONE_PATTERN.matcher(value).matches()) {
            throw new IllegalArgumentException("手机号格式不正确");
        }
        return new Phone(value);
    }

    /**
     * 创建空手机号
     */
    public static Phone empty() {
        return new Phone(null);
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
        Phone phone = (Phone) o;
        return Objects.equals(value, phone.value);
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
