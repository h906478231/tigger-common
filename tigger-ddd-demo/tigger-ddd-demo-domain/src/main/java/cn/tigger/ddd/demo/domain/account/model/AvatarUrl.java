package cn.tigger.ddd.demo.domain.account.model;

import java.util.Objects;

public class AvatarUrl {

    private final String value;

    private AvatarUrl(String value) {
        this.value = value;
    }

    public static AvatarUrl of(String value) {
        if (value == null || value.trim().isEmpty()) {
            return empty();
        }
        String normalized = value.trim();
        if (normalized.length() > 512) {
            throw new IllegalArgumentException("Avatar url is too long");
        }
        return new AvatarUrl(normalized);
    }

    public static AvatarUrl empty() {
        return new AvatarUrl(null);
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
        AvatarUrl avatarUrl = (AvatarUrl) o;
        return Objects.equals(value, avatarUrl.value);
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