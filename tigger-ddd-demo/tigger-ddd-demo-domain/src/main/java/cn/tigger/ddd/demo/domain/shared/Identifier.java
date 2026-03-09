package cn.tigger.ddd.demo.domain.shared;

import com.fasterxml.jackson.annotation.JsonValue;

import java.util.Objects;

public abstract class Identifier<T> {

    private final T value;

    protected Identifier(T value) {
        if (value == null) {
            throw new IllegalArgumentException("Identifier value must not be null");
        }
        this.value = value;
    }

    @JsonValue
    public T getValue() {
        return value;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Identifier<?> that = (Identifier<?>) o;
        return Objects.equals(value, that.value);
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "(" + value + ")";
    }
}