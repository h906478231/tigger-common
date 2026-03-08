package cn.tigger.ddd.demo.domain.account.model;

import java.util.Objects;

public class EncryptedPassword {

    private final String encryptedValue;

    public EncryptedPassword(String encryptedValue) {
        if (encryptedValue == null || encryptedValue.trim().isEmpty()) {
            throw new IllegalArgumentException("Encrypted password must not be blank");
        }
        this.encryptedValue = encryptedValue;
    }

    public static EncryptedPassword fromRaw(String rawPassword, PasswordEncryptor encryptor) {
        return fromRaw(new PlainPassword(rawPassword), encryptor);
    }

    public static EncryptedPassword fromRaw(PlainPassword rawPassword, PasswordEncryptor encryptor) {
        if (rawPassword == null) {
            throw new IllegalArgumentException("Raw password must not be null");
        }
        return new EncryptedPassword(encryptor.encrypt(rawPassword.getValue()));
    }

    public boolean matches(String rawPassword, PasswordEncryptor encryptor) {
        return matches(new PlainPassword(rawPassword), encryptor);
    }

    public boolean matches(PlainPassword rawPassword, PasswordEncryptor encryptor) {
        if (rawPassword == null) {
            return false;
        }
        return encryptor.matches(rawPassword.getValue(), this.encryptedValue);
    }

    public String getEncryptedValue() {
        return encryptedValue;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        EncryptedPassword password = (EncryptedPassword) o;
        return Objects.equals(encryptedValue, password.encryptedValue);
    }

    @Override
    public int hashCode() {
        return Objects.hash(encryptedValue);
    }
}