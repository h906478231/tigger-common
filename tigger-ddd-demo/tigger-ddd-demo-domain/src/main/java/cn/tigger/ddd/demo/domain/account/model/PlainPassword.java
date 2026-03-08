package cn.tigger.ddd.demo.domain.account.model;

import java.util.Objects;

public class PlainPassword {

    private final String value;

    public PlainPassword(String value) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException("Password must not be blank");
        }
        this.value = value;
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
        PlainPassword that = (PlainPassword) o;
        return Objects.equals(value, that.value);
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }

    @Override
    public String toString() {
        return "PlainPassword(******)";
    }
}