package cn.tigger.ddd.demo.application.common.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 通用命令执行结果
 */
@Getter
@AllArgsConstructor
public class CommandResultDto {

    private final boolean success;
    private final String message;

    public static CommandResultDto success() {
        return new CommandResultDto(true, "OK");
    }
}
