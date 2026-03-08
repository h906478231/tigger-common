package cn.tigger.ddd.demo.application.common.dto;

public final class UserIdDTO {

    private final String userId;

    public UserIdDTO(String userId) {
        this.userId = userId;
    }

    public String getUserId() {
        return userId;
    }
}