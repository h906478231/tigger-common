package cn.tigger.ddd.demo.domain.shared;

import java.util.Objects;

/**
 * 聚合ID基类
 * <p>所有聚合标识符的抽象父类，不可变，通过内部值定义相等性</p>
 *
 * @param <T> ID值的类型
 */
public abstract class Identifier<T> {

    private final T value;

    protected Identifier(T value) {
        if (value == null) {
            throw new IllegalArgumentException("Identifier value must not be null");
        }
        this.value = value;
    }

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
