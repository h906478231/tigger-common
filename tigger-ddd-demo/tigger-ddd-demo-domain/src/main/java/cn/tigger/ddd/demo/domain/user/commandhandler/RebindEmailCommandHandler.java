package cn.tigger.ddd.demo.domain.user.commandhandler;

import cn.tigger.ddd.demo.domain.shared.DomainException;
import cn.tigger.ddd.demo.domain.user.aggregate.UserAccount;
import cn.tigger.ddd.demo.domain.user.command.RebindEmailCommand;
import cn.tigger.ddd.demo.domain.user.model.Email;
import cn.tigger.ddd.demo.domain.user.model.UserId;
import cn.tigger.ddd.demo.domain.user.repository.UserAccountRepository;
import cn.tigger.ddd.demo.domain.user.service.VerificationTokenVerifier;
import lombok.AllArgsConstructor;

/**
 * 换绑邮箱命令处理器
 */
@AllArgsConstructor
public class RebindEmailCommandHandler {

    private final UserAccountRepository userAccountRepository;
    private final VerificationTokenVerifier verificationTokenVerifier;

    public void handle(RebindEmailCommand command) {
        verificationTokenVerifier.verify(command.getVerificationToken(), command.getNewEmail(), "REBIND_EMAIL");
        UserAccount aggregate = userAccountRepository.findById(new UserId(command.getUserId()));
        if (aggregate == null) {
            throw new DomainException("USER_NOT_FOUND", "User not found");
        }
        aggregate.rebindEmail(Email.of(command.getNewEmail()));
        userAccountRepository.save(aggregate);
    }
}
