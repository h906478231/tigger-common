package cn.tigger.ddd.demo.application.user;

import cn.tigger.ddd.demo.application.common.dto.CommandResultDto;
import cn.tigger.ddd.demo.application.common.dto.UserIdDto;
import cn.tigger.ddd.demo.application.user.req.ChangePasswordReq;
import cn.tigger.ddd.demo.application.user.req.DisableAccountReq;
import cn.tigger.ddd.demo.application.user.req.EnableAccountReq;
import cn.tigger.ddd.demo.application.user.req.LockAccountReq;
import cn.tigger.ddd.demo.application.user.req.LoginReq;
import cn.tigger.ddd.demo.application.user.req.LogoutReq;
import cn.tigger.ddd.demo.application.user.req.RebindEmailReq;
import cn.tigger.ddd.demo.application.user.req.RebindPhoneReq;
import cn.tigger.ddd.demo.application.user.req.RegisterAccountReq;
import cn.tigger.ddd.demo.application.user.req.ResetPasswordReq;
import cn.tigger.ddd.demo.application.user.req.UnlockAccountReq;
import cn.tigger.ddd.demo.application.user.req.UpdateProfileReq;
import cn.tigger.ddd.demo.domain.user.command.ChangePasswordCommand;
import cn.tigger.ddd.demo.domain.user.command.DisableAccountCommand;
import cn.tigger.ddd.demo.domain.user.command.EnableAccountCommand;
import cn.tigger.ddd.demo.domain.user.command.LockAccountCommand;
import cn.tigger.ddd.demo.domain.user.command.LoginCommand;
import cn.tigger.ddd.demo.domain.user.command.LogoutCommand;
import cn.tigger.ddd.demo.domain.user.command.RebindEmailCommand;
import cn.tigger.ddd.demo.domain.user.command.RebindPhoneCommand;
import cn.tigger.ddd.demo.domain.user.command.RegisterAccountCommand;
import cn.tigger.ddd.demo.domain.user.command.ResetPasswordCommand;
import cn.tigger.ddd.demo.domain.user.command.UnlockAccountCommand;
import cn.tigger.ddd.demo.domain.user.command.UpdateProfileCommand;
import cn.tigger.ddd.demo.domain.user.commandhandler.ChangePasswordCommandHandler;
import cn.tigger.ddd.demo.domain.user.commandhandler.DisableAccountCommandHandler;
import cn.tigger.ddd.demo.domain.user.commandhandler.EnableAccountCommandHandler;
import cn.tigger.ddd.demo.domain.user.commandhandler.LockAccountCommandHandler;
import cn.tigger.ddd.demo.domain.user.commandhandler.LoginCommandHandler;
import cn.tigger.ddd.demo.domain.user.commandhandler.LogoutCommandHandler;
import cn.tigger.ddd.demo.domain.user.commandhandler.RebindEmailCommandHandler;
import cn.tigger.ddd.demo.domain.user.commandhandler.RebindPhoneCommandHandler;
import cn.tigger.ddd.demo.domain.user.commandhandler.RegisterAccountCommandHandler;
import cn.tigger.ddd.demo.domain.user.commandhandler.ResetPasswordCommandHandler;
import cn.tigger.ddd.demo.domain.user.commandhandler.UnlockAccountCommandHandler;
import cn.tigger.ddd.demo.domain.user.commandhandler.UpdateProfileCommandHandler;
import cn.tigger.ddd.demo.domain.user.model.UserId;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 用户账号应用服务
 */
@Service
@AllArgsConstructor
public class UserAccountApplicationService {

    private final RegisterAccountCommandHandler registerAccountCommandHandler;
    private final LoginCommandHandler loginCommandHandler;
    private final LogoutCommandHandler logoutCommandHandler;
    private final UpdateProfileCommandHandler updateProfileCommandHandler;
    private final ChangePasswordCommandHandler changePasswordCommandHandler;
    private final ResetPasswordCommandHandler resetPasswordCommandHandler;
    private final RebindPhoneCommandHandler rebindPhoneCommandHandler;
    private final RebindEmailCommandHandler rebindEmailCommandHandler;
    private final DisableAccountCommandHandler disableAccountCommandHandler;
    private final EnableAccountCommandHandler enableAccountCommandHandler;
    private final LockAccountCommandHandler lockAccountCommandHandler;
    private final UnlockAccountCommandHandler unlockAccountCommandHandler;

    @Transactional(rollbackFor = Exception.class)
    public UserIdDto register(RegisterAccountReq req) {
        RegisterAccountCommand command = new RegisterAccountCommand(
                req.getUsername(),
                req.getPassword(),
                req.getEmail(),
                req.getPhone(),
                req.getVerificationToken()
        );
        UserId userId = registerAccountCommandHandler.handle(command);
        return new UserIdDto(userId.getValue());
    }

    @Transactional(rollbackFor = Exception.class)
    public CommandResultDto login(LoginReq req) {
        LoginCommand command = new LoginCommand(req.getUsername(), req.getPassword());
        loginCommandHandler.handle(command);
        return CommandResultDto.success();
    }

    @Transactional(rollbackFor = Exception.class)
    public CommandResultDto logout(LogoutReq req) {
        LogoutCommand command = new LogoutCommand(req.getUserId());
        logoutCommandHandler.handle(command);
        return CommandResultDto.success();
    }

    @Transactional(rollbackFor = Exception.class)
    public CommandResultDto updateProfile(UpdateProfileReq req) {
        UpdateProfileCommand command = new UpdateProfileCommand(req.getUserId(), req.getNickname(), req.getAvatar());
        updateProfileCommandHandler.handle(command);
        return CommandResultDto.success();
    }

    @Transactional(rollbackFor = Exception.class)
    public CommandResultDto changePassword(ChangePasswordReq req) {
        ChangePasswordCommand command = new ChangePasswordCommand(req.getUserId(), req.getOldPassword(), req.getNewPassword());
        changePasswordCommandHandler.handle(command);
        return CommandResultDto.success();
    }

    @Transactional(rollbackFor = Exception.class)
    public CommandResultDto resetPassword(ResetPasswordReq req) {
        ResetPasswordCommand command = new ResetPasswordCommand(req.getUsername(), req.getNewPassword(), req.getVerificationToken());
        resetPasswordCommandHandler.handle(command);
        return CommandResultDto.success();
    }

    @Transactional(rollbackFor = Exception.class)
    public CommandResultDto rebindPhone(RebindPhoneReq req) {
        RebindPhoneCommand command = new RebindPhoneCommand(req.getUserId(), req.getNewPhone(), req.getVerificationToken());
        rebindPhoneCommandHandler.handle(command);
        return CommandResultDto.success();
    }

    @Transactional(rollbackFor = Exception.class)
    public CommandResultDto rebindEmail(RebindEmailReq req) {
        RebindEmailCommand command = new RebindEmailCommand(req.getUserId(), req.getNewEmail(), req.getVerificationToken());
        rebindEmailCommandHandler.handle(command);
        return CommandResultDto.success();
    }

    @Transactional(rollbackFor = Exception.class)
    public CommandResultDto disable(DisableAccountReq req) {
        DisableAccountCommand command = new DisableAccountCommand(req.getTargetUserId(), req.getReason(), req.getOperatorId());
        disableAccountCommandHandler.handle(command);
        return CommandResultDto.success();
    }

    @Transactional(rollbackFor = Exception.class)
    public CommandResultDto enable(EnableAccountReq req) {
        EnableAccountCommand command = new EnableAccountCommand(req.getTargetUserId(), req.getOperatorId());
        enableAccountCommandHandler.handle(command);
        return CommandResultDto.success();
    }

    @Transactional(rollbackFor = Exception.class)
    public CommandResultDto lock(LockAccountReq req) {
        LockAccountCommand command = new LockAccountCommand(req.getUserId());
        lockAccountCommandHandler.handle(command);
        return CommandResultDto.success();
    }

    @Transactional(rollbackFor = Exception.class)
    public CommandResultDto unlock(UnlockAccountReq req) {
        UnlockAccountCommand command = new UnlockAccountCommand(req.getUserId(), req.getOperatorId());
        unlockAccountCommandHandler.handle(command);
        return CommandResultDto.success();
    }
}
