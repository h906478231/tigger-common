package cn.tigger.ddd.demo.application.account.req;

public final class UpdateProfileReq {

    private final String userId;
    private final String nickname;
    private final String avatarUrl;

    public UpdateProfileReq(String userId, String nickname, String avatarUrl) {
        this.userId = userId;
        this.nickname = nickname;
        this.avatarUrl = avatarUrl;
    }

    public String getUserId() { return userId; }
    public String getNickname() { return nickname; }
    public String getAvatarUrl() { return avatarUrl; }
}