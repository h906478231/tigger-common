package cn.tigger.ddd.demo.application.account;

import cn.tigger.ddd.demo.application.account.req.ChangePasswordReq;
import cn.tigger.ddd.demo.application.account.req.LoginReq;
import cn.tigger.ddd.demo.application.account.req.LogoutReq;
import cn.tigger.ddd.demo.application.account.req.RebindEmailReq;
import cn.tigger.ddd.demo.application.account.req.RebindPhoneReq;
import cn.tigger.ddd.demo.application.account.req.RegisterAccountReq;
import cn.tigger.ddd.demo.application.account.req.ResetPasswordReq;
import cn.tigger.ddd.demo.application.account.req.UpdateProfileReq;
import cn.tigger.ddd.demo.application.common.dto.CommandResultDTO;
import cn.tigger.ddd.demo.application.common.dto.LoginResultDTO;
import cn.tigger.ddd.demo.application.common.dto.UserIdDTO;
import cn.tigger.ddd.demo.domain.account.api.ChangePasswordCommandHandler;
import cn.tigger.ddd.demo.domain.account.api.LoginCommandHandler;
import cn.tigger.ddd.demo.domain.account.api.LoginCommandResult;
import cn.tigger.ddd.demo.domain.account.api.LogoutCommandHandler;
import cn.tigger.ddd.demo.domain.account.api.RebindEmailCommandHandler;
import cn.tigger.ddd.demo.domain.account.api.RebindPhoneCommandHandler;
import cn.tigger.ddd.demo.domain.account.api.RegisterAccountCommandHandler;
import cn.tigger.ddd.demo.domain.account.api.ResetPasswordCommandHandler;
import cn.tigger.ddd.demo.domain.account.api.UpdateProfileCommandHandler;
import cn.tigger.ddd.demo.domain.account.command.ChangePasswordCommand;
import cn.tigger.ddd.demo.domain.account.command.LoginCommand;
import cn.tigger.ddd.demo.domain.account.command.LogoutCommand;
import cn.tigger.ddd.demo.domain.account.command.RebindEmailCommand;
import cn.tigger.ddd.demo.domain.account.command.RebindPhoneCommand;
import cn.tigger.ddd.demo.domain.account.command.RegisterAccountCommand;
import cn.tigger.ddd.demo.domain.account.command.ResetPasswordCommand;
import cn.tigger.ddd.demo.domain.account.command.UpdateProfileCommand;
import cn.tigger.ddd.demo.domain.account.model.AvatarUrl;
import cn.tigger.ddd.demo.domain.account.model.Email;
import cn.tigger.ddd.demo.domain.account.model.Nickname;
import cn.tigger.ddd.demo.domain.account.model.Phone;
import cn.tigger.ddd.demo.domain.account.model.PlainPassword;
import cn.tigger.ddd.demo.domain.account.model.UserId;
import cn.tigger.ddd.demo.domain.account.model.Username;
import cn.tigger.ddd.demo.domain.verification.model.VerificationTokenValue;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AccountApplicationService {

    private final RegisterAccountCommandHandler registerAccountCommandHandler;
    private final LoginCommandHandler loginCommandHandler;
    private final LogoutCommandHandler logoutCommandHandler;
    private final UpdateProfileCommandHandler updateProfileCommandHandler;
    private final ChangePasswordCommandHandler changePasswordCommandHandler;
    private final ResetPasswordCommandHandler resetPasswordCommandHandler;
    private final RebindPhoneCommandHandler rebindPhoneCommandHandler;
    private final RebindEmailCommandHandler rebindEmailCommandHandler;

    public AccountApplicationService(RegisterAccountCommandHandler registerAccountCommandHandler,
                                     LoginCommandHandler loginCommandHandler,
                                     LogoutCommandHandler logoutCommandHandler,
                                     UpdateProfileCommandHandler updateProfileCommandHandler,
                                     ChangePasswordCommandHandler changePasswordCommandHandler,
                                     ResetPasswordCommandHandler resetPasswordCommandHandler,
                                     RebindPhoneCommandHandler rebindPhoneCommandHandler,
                                     RebindEmailCommandHandler rebindEmailCommandHandler) {
        this.registerAccountCommandHandler = registerAccountCommandHandler;
        this.loginCommandHandler = loginCommandHandler;
        this.logoutCommandHandler = logoutCommandHandler;
        this.updateProfileCommandHandler = updateProfileCommandHandler;
        this.changePasswordCommandHandler = changePasswordCommandHandler;
        this.resetPasswordCommandHandler = resetPasswordCommandHandler;
        this.rebindPhoneCommandHandler = rebindPhoneCommandHandler;
        this.rebindEmailCommandHandler = rebindEmailCommandHandler;
    }

    @Transactional(rollbackFor = Exception.class)
    public UserIdDTO registerAccount(RegisterAccountReq req) {
        RegisterAccountCommand command = new RegisterAccountCommand(
                new Username(req.getUsername()),
                new PlainPassword(req.getPassword()),
                toOptionalEmail(req.getEmail()),
                toOptionalPhone(req.getPhone()),
                new VerificationTokenValue(req.getVerificationToken())
        );
        return new UserIdDTO(registerAccountCommandHandler.handle(command).getValue());
    }

    @Transactional(rollbackFor = Exception.class)
    public LoginResultDTO login(LoginReq req) {
        LoginCommandResult result = loginCommandHandler.handle(new LoginCommand(
                new Username(req.getUsername()),
                new PlainPassword(req.getPassword())
        ));
        return LoginResultDTO.from(result);
    }

    @Transactional(rollbackFor = Exception.class)
    public CommandResultDTO logout(LogoutReq req) {
        logoutCommandHandler.handle(new LogoutCommand(new UserId(req.getUserId())));
        return CommandResultDTO.success();
    }

    @Transactional(rollbackFor = Exception.class)
    public CommandResultDTO updateProfile(UpdateProfileReq req) {
        updateProfileCommandHandler.handle(new UpdateProfileCommand(
                new UserId(req.getUserId()),
                Nickname.of(req.getNickname()),
                AvatarUrl.of(req.getAvatarUrl())
        ));
        return CommandResultDTO.success();
    }

    @Transactional(rollbackFor = Exception.class)
    public CommandResultDTO changePassword(ChangePasswordReq req) {
        changePasswordCommandHandler.handle(new ChangePasswordCommand(
                new UserId(req.getUserId()),
                new PlainPassword(req.getOldPassword()),
                new PlainPassword(req.getNewPassword())
        ));
        return CommandResultDTO.success();
    }

    @Transactional(rollbackFor = Exception.class)
    public CommandResultDTO resetPassword(ResetPasswordReq req) {
        resetPasswordCommandHandler.handle(new ResetPasswordCommand(
                new Username(req.getUsername()),
                new PlainPassword(req.getNewPassword()),
                new VerificationTokenValue(req.getVerificationToken())
        ));
        return CommandResultDTO.success();
    }

    @Transactional(rollbackFor = Exception.class)
    public CommandResultDTO rebindPhone(RebindPhoneReq req) {
        rebindPhoneCommandHandler.handle(new RebindPhoneCommand(
                new UserId(req.getUserId()),
                Phone.of(req.getNewPhone()),
                new VerificationTokenValue(req.getVerificationToken())
        ));
        return CommandResultDTO.success();
    }

    @Transactional(rollbackFor = Exception.class)
    public CommandResultDTO rebindEmail(RebindEmailReq req) {
        rebindEmailCommandHandler.handle(new RebindEmailCommand(
                new UserId(req.getUserId()),
                Email.of(req.getNewEmail()),
                new VerificationTokenValue(req.getVerificationToken())
        ));
        return CommandResultDTO.success();
    }

    private Email toOptionalEmail(String value) {
        return value == null || value.trim().isEmpty() ? Email.empty() : Email.of(value);
    }

    private Phone toOptionalPhone(String value) {
        return value == null || value.trim().isEmpty() ? Phone.empty() : Phone.of(value);
    }
}