package cn.tigger.ddd.demo.domain.verification.model;

import java.util.Objects;

public class VerificationTokenValue {

    private final String value;

    public VerificationTokenValue(String value) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException("Verification token must not be blank");
        }
        this.value = value.trim();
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
        VerificationTokenValue that = (VerificationTokenValue) o;
        return Objects.equals(value, that.value);
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }

    @Override
    public String toString() {
        return value;
    }
}