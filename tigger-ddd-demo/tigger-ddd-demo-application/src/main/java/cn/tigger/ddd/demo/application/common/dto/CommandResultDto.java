package cn.tigger.ddd.demo.application.common.dto;

public final class CommandResultDTO {

    private final boolean success;
    private final String code;
    private final String message;

    public CommandResultDTO(boolean success, String code, String message) {
        this.success = success;
        this.code = code;
        this.message = message;
    }

    public static CommandResultDTO success() {
        return new CommandResultDTO(true, "OK", "OK");
    }

    public static CommandResultDTO failure(String code, String message) {
        return new CommandResultDTO(false, code, message);
    }

    public boolean isSuccess() {
        return success;
    }

    public String getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }
}