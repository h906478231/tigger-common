package cn.tigger.ddd.demo.domain.account.model;

import java.util.Objects;

/**
 * 用户名值对象
 * <p>不可变，创建后不可修改。长度限制 3-32 字符</p>
 */
public class Username {

    private final String value;

    public Username(String value) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException("用户名不能为空");
        }
        if (value.length() < 3 || value.length() > 32) {
            throw new IllegalArgumentException("用户名长度必须在3-32字符之间");
        }
        this.value = value;
    }

    public String getValue() {
        return value;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Username username = (Username) o;
        return Objects.equals(value, username.value);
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
