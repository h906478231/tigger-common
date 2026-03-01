package cn.tigger.ddd.demo.application.verification;

import cn.tigger.ddd.demo.application.common.dto.CommandResultDTO;
import cn.tigger.ddd.demo.application.common.dto.VerificationTokenDTO;
import cn.tigger.ddd.demo.application.verification.req.SendVerificationCodeReq;
import cn.tigger.ddd.demo.application.verification.req.VerifyCodeReq;
import cn.tigger.ddd.demo.domain.verification.command.SendVerificationCodeCommand;
import cn.tigger.ddd.demo.domain.verification.command.VerifyCodeCommand;
import lombok.AllArgsConstructor;
import lombok.var;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 验证码应用服务
 */
@Service
@AllArgsConstructor
public class VerificationCodeApplicationService {

    private final SendVerificationCodeCommand.Handler sendVerificationCodeCommandHandler;
    private final VerifyCodeCommand.Handler verifyCodeCommandHandler;

    @Transactional(rollbackFor = Exception.class)
    public CommandResultDTO sendCode(SendVerificationCodeReq req) {
        SendVerificationCodeCommand command = new SendVerificationCodeCommand(
                req.getTarget(), req.getPurpose(), req.getChannel());
        sendVerificationCodeCommandHandler.handle(command);
        return CommandResultDTO.success();
    }

    @Transactional(rollbackFor = Exception.class)
    public VerificationTokenDTO verifyCode(VerifyCodeReq req) {
        VerifyCodeCommand command = new VerifyCodeCommand(req.getTarget(), req.getCode(), req.getPurpose());
        var token = verifyCodeCommandHandler.handle(command);
        return new VerificationTokenDTO(token.getToken(), token.getTarget(), token.getPurpose(), token.getExpireAt());
    }
}
