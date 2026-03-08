package cn.tigger.ddd.demo.application.account.req;

public final class LoginReq {

    private final String username;
    private final String password;

    public LoginReq(String username, String password) {
        this.username = username;
        this.password = password;
    }

    public String getUsername() { return username; }
    public String getPassword() { return password; }
}