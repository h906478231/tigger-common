package cn.tigger.ddd.demo.application.verification;

import cn.tigger.ddd.demo.application.common.dto.CommandResultDto;
import cn.tigger.ddd.demo.application.common.dto.VerificationTokenDto;
import cn.tigger.ddd.demo.application.verification.req.SendVerificationCodeReq;
import cn.tigger.ddd.demo.application.verification.req.VerifyCodeReq;
import cn.tigger.ddd.demo.domain.verification.command.SendVerificationCodeCommand;
import cn.tigger.ddd.demo.domain.verification.command.VerifyCodeCommand;
import cn.tigger.ddd.demo.domain.verification.commandhandler.SendVerificationCodeCommandHandler;
import cn.tigger.ddd.demo.domain.verification.commandhandler.VerifyCodeCommandHandler;
import cn.tigger.ddd.demo.domain.verification.model.VerificationToken;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 验证码应用服务
 */
@Service
@AllArgsConstructor
public class VerificationCodeApplicationService {

    private final SendVerificationCodeCommandHandler sendVerificationCodeCommandHandler;
    private final VerifyCodeCommandHandler verifyCodeCommandHandler;

    @Transactional(rollbackFor = Exception.class)
    public CommandResultDto sendCode(SendVerificationCodeReq req) {
        SendVerificationCodeCommand command = new SendVerificationCodeCommand(
                req.getTarget(), req.getPurpose(), req.getChannel());
        sendVerificationCodeCommandHandler.handle(command);
        return CommandResultDto.success();
    }

    @Transactional(rollbackFor = Exception.class)
    public VerificationTokenDto verifyCode(VerifyCodeReq req) {
        VerifyCodeCommand command = new VerifyCodeCommand(req.getTarget(), req.getCode(), req.getPurpose());
        VerificationToken token = verifyCodeCommandHandler.handle(command);
        return new VerificationTokenDto(token.getToken(), token.getTarget(), token.getPurpose(), token.getExpireAt());
    }
}
