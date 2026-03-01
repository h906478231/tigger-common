package cn.tigger.ddd.demo.application.user;

import cn.tigger.ddd.demo.application.common.dto.CommandResultDTO;
import cn.tigger.ddd.demo.application.common.dto.UserIdDTO;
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
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 用户账号应用服务
 */
@Service
@AllArgsConstructor
public class UserAccountApplicationService {

    private final RegisterAccountCommand.Handler registerAccountCommandHandler;
    private final LoginCommand.Handler loginCommandHandler;
    private final LogoutCommand.Handler logoutCommandHandler;
    private final UpdateProfileCommand.Handler updateProfileCommandHandler;
    private final ChangePasswordCommand.Handler changePasswordCommandHandler;
    private final ResetPasswordCommand.Handler resetPasswordCommandHandler;
    private final RebindPhoneCommand.Handler rebindPhoneCommandHandler;
    private final RebindEmailCommand.Handler rebindEmailCommandHandler;
    private final DisableAccountCommand.Handler disableAccountCommandHandler;
    private final EnableAccountCommand.Handler enableAccountCommandHandler;
    private final LockAccountCommand.Handler lockAccountCommandHandler;
    private final UnlockAccountCommand.Handler unlockAccountCommandHandler;

    @Transactional(rollbackFor = Exception.class)
    public UserIdDTO register(RegisterAccountReq req) {
        RegisterAccountCommand command = new RegisterAccountCommand(
                req.getUsername(),
                req.getPassword(),
                req.getEmail(),
                req.getPhone(),
                req.getVerificationToken()
        );
        return new UserIdDTO(registerAccountCommandHandler.handle(command).getValue());
    }

    @Transactional(rollbackFor = Exception.class)
    public CommandResultDTO login(LoginReq req) {
        LoginCommand command = new LoginCommand(req.getUsername(), req.getPassword());
        loginCommandHandler.handle(command);
        return CommandResultDTO.success();
    }

    @Transactional(rollbackFor = Exception.class)
    public CommandResultDTO logout(LogoutReq req) {
        LogoutCommand command = new LogoutCommand(req.getUserId());
        logoutCommandHandler.handle(command);
        return CommandResultDTO.success();
    }

    @Transactional(rollbackFor = Exception.class)
    public CommandResultDTO updateProfile(UpdateProfileReq req) {
        UpdateProfileCommand command = new UpdateProfileCommand(req.getUserId(), req.getNickname(), req.getAvatar());
        updateProfileCommandHandler.handle(command);
        return CommandResultDTO.success();
    }

    @Transactional(rollbackFor = Exception.class)
    public CommandResultDTO changePassword(ChangePasswordReq req) {
        ChangePasswordCommand command = new ChangePasswordCommand(req.getUserId(), req.getOldPassword(), req.getNewPassword());
        changePasswordCommandHandler.handle(command);
        return CommandResultDTO.success();
    }

    @Transactional(rollbackFor = Exception.class)
    public CommandResultDTO resetPassword(ResetPasswordReq req) {
        ResetPasswordCommand command = new ResetPasswordCommand(req.getUsername(), req.getNewPassword(), req.getVerificationToken());
        resetPasswordCommandHandler.handle(command);
        return CommandResultDTO.success();
    }

    @Transactional(rollbackFor = Exception.class)
    public CommandResultDTO rebindPhone(RebindPhoneReq req) {
        RebindPhoneCommand command = new RebindPhoneCommand(req.getUserId(), req.getNewPhone(), req.getVerificationToken());
        rebindPhoneCommandHandler.handle(command);
        return CommandResultDTO.success();
    }

    @Transactional(rollbackFor = Exception.class)
    public CommandResultDTO rebindEmail(RebindEmailReq req) {
        RebindEmailCommand command = new RebindEmailCommand(req.getUserId(), req.getNewEmail(), req.getVerificationToken());
        rebindEmailCommandHandler.handle(command);
        return CommandResultDTO.success();
    }

    @Transactional(rollbackFor = Exception.class)
    public CommandResultDTO disable(DisableAccountReq req) {
        DisableAccountCommand command = new DisableAccountCommand(req.getTargetUserId(), req.getReason(), req.getOperatorId());
        disableAccountCommandHandler.handle(command);
        return CommandResultDTO.success();
    }

    @Transactional(rollbackFor = Exception.class)
    public CommandResultDTO enable(EnableAccountReq req) {
        EnableAccountCommand command = new EnableAccountCommand(req.getTargetUserId(), req.getOperatorId());
        enableAccountCommandHandler.handle(command);
        return CommandResultDTO.success();
    }

    @Transactional(rollbackFor = Exception.class)
    public CommandResultDTO lock(LockAccountReq req) {
        LockAccountCommand command = new LockAccountCommand(req.getUserId());
        lockAccountCommandHandler.handle(command);
        return CommandResultDTO.success();
    }

    @Transactional(rollbackFor = Exception.class)
    public CommandResultDTO unlock(UnlockAccountReq req) {
        UnlockAccountCommand command = new UnlockAccountCommand(req.getUserId(), req.getOperatorId());
        unlockAccountCommandHandler.handle(command);
        return CommandResultDTO.success();
    }
}
