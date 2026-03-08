package cn.tigger.ddd.demo.domain.account.model;

import java.util.Objects;

public class Nickname {

    private final String value;

    private Nickname(String value) {
        this.value = value;
    }

    public static Nickname of(String value) {
        if (value == null || value.trim().isEmpty()) {
            return empty();
        }
        String normalized = value.trim();
        if (normalized.length() > 64) {
            throw new IllegalArgumentException("Nickname is too long");
        }
        return new Nickname(normalized);
    }

    public static Nickname empty() {
        return new Nickname(null);
    }

    public boolean isEmpty() {
        return value == null;
    }

    public String getValue() {
        return value;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        Nickname nickname = (Nickname) o;
        return Objects.equals(value, nickname.value);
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