package cn.tigger.ddd.demo.domain.verification.model;

import java.util.Objects;
import java.util.regex.Pattern;

public class VerificationCodeValue {

    private static final Pattern CODE_PATTERN = Pattern.compile("^\\d{6}$");

    private final String value;

    public VerificationCodeValue(String value) {
        if (value == null || !CODE_PATTERN.matcher(value.trim()).matches()) {
            throw new IllegalArgumentException("Verification code must be 6 digits");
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
        VerificationCodeValue that = (VerificationCodeValue) o;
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