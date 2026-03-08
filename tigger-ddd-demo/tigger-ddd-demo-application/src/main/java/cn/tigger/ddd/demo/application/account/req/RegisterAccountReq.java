package cn.tigger.ddd.demo.application.account.req;

public final class RegisterAccountReq {

    private final String username;
    private final String password;
    private final String email;
    private final String phone;
    private final String verificationToken;

    public RegisterAccountReq(String username, String password, String email, String phone, String verificationToken) {
        this.username = username;
        this.password = password;
        this.email = email;
        this.phone = phone;
        this.verificationToken = verificationToken;
    }

    public String getUsername() { return username; }
    public String getPassword() { return password; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public String getVerificationToken() { return verificationToken; }
}