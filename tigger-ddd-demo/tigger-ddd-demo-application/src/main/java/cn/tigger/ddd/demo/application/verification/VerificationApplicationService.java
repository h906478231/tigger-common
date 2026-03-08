package cn.tigger.ddd.demo.application.verification;

import cn.tigger.ddd.demo.application.common.dto.CommandResultDTO;
import cn.tigger.ddd.demo.application.common.dto.VerificationTokenDTO;
import cn.tigger.ddd.demo.application.verification.req.SendVerificationCodeReq;
import cn.tigger.ddd.demo.application.verification.req.VerifyCodeReq;
import cn.tigger.ddd.demo.domain.verification.api.SendVerificationCodeCommandHandler;
import cn.tigger.ddd.demo.domain.verification.api.VerifyCodeCommandHandler;
import cn.tigger.ddd.demo.domain.verification.command.SendVerificationCodeCommand;
import cn.tigger.ddd.demo.domain.verification.command.VerifyCodeCommand;
import cn.tigger.ddd.demo.domain.verification.model.CodePurpose;
import cn.tigger.ddd.demo.domain.verification.model.VerificationChannel;
import cn.tigger.ddd.demo.domain.verification.model.VerificationCodeValue;
import cn.tigger.ddd.demo.domain.verification.model.VerificationTarget;
import cn.tigger.ddd.demo.domain.verification.model.VerificationToken;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class VerificationApplicationService {

    private final SendVerificationCodeCommandHandler sendVerificationCodeCommandHandler;
    private final VerifyCodeCommandHandler verifyCodeCommandHandler;

    public VerificationApplicationService(SendVerificationCodeCommandHandler sendVerificationCodeCommandHandler,
                                          VerifyCodeCommandHandler verifyCodeCommandHandler) {
        this.sendVerificationCodeCommandHandler = sendVerificationCodeCommandHandler;
        this.verifyCodeCommandHandler = verifyCodeCommandHandler;
    }

    @Transactional(rollbackFor = Exception.class)
    public CommandResultDTO sendVerificationCode(SendVerificationCodeReq req) {
        SendVerificationCodeCommand command = new SendVerificationCodeCommand(
                new VerificationTarget(req.getTarget()),
                CodePurpose.valueOf(req.getPurpose()),
                VerificationChannel.valueOf(req.getChannel())
        );
        sendVerificationCodeCommandHandler.handle(command);
        return CommandResultDTO.success();
    }

    @Transactional(rollbackFor = Exception.class)
    public VerificationTokenDTO verifyCode(VerifyCodeReq req) {
        VerifyCodeCommand command = new VerifyCodeCommand(
                new VerificationTarget(req.getTarget()),
                new VerificationCodeValue(req.getCode()),
                CodePurpose.valueOf(req.getPurpose())
        );
        VerificationToken token = verifyCodeCommandHandler.handle(command);
        return new VerificationTokenDTO(token.getToken().getValue(), token.getPurpose().name());
    }
}