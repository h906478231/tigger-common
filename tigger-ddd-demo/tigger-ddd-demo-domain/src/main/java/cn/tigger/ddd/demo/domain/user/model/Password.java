package cn.tigger.ddd.demo.domain.user.model;

import java.util.Objects;

/**
 * 密码值对象
 * <p>不可变，持有已加密的密码值。加密和比对逻辑委托给 {@link PasswordEncryptor}</p>
 */
public class Password {

    private final String encryptedValue;

    public Password(String encryptedValue) {
        if (encryptedValue == null || encryptedValue.trim().isEmpty()) {
            throw new IllegalArgumentException("加密密码不能为空");
        }
        this.encryptedValue = encryptedValue;
    }

    /**
     * 使用原始密码和加密器创建密码值对象
     */
    public static Password fromRaw(String rawPassword, PasswordEncryptor encryptor) {
        if (rawPassword == null || rawPassword.trim().isEmpty()) {
            throw new IllegalArgumentException("密码不能为空");
        }
        return new Password(encryptor.encrypt(rawPassword));
    }

    /**
     * 比对原始密码是否匹配
     */
    public boolean matches(String rawPassword, PasswordEncryptor encryptor) {
        return encryptor.matches(rawPassword, this.encryptedValue);
    }

    public String getEncryptedValue() {
        return encryptedValue;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Password password = (Password) o;
        return Objects.equals(encryptedValue, password.encryptedValue);
    }

    @Override
    public int hashCode() {
        return Objects.hash(encryptedValue);
    }
}
