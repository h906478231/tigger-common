package cn.tigger.ddd.demo.domain.account.model;

/**
 * 密码加密器接口
 * <p>定义在领域层，具体加密实现在基础设施层</p>
 */
public interface PasswordEncryptor {

    /**
     * 加密原始密码
     */
    String encrypt(String raw);

    /**
     * 比对原始密码与加密后的密码
     */
    boolean matches(String raw, String encrypted);
}
