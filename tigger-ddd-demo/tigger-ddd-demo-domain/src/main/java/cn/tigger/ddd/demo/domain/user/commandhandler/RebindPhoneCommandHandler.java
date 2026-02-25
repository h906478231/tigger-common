package cn.tigger.ddd.demo.domain.user.commandhandler;

import cn.tigger.ddd.demo.domain.shared.DomainException;
import cn.tigger.ddd.demo.domain.user.aggregate.UserAccount;
import cn.tigger.ddd.demo.domain.user.command.RebindPhoneCommand;
import cn.tigger.ddd.demo.domain.user.model.Phone;
import cn.tigger.ddd.demo.domain.user.model.UserId;
import cn.tigger.ddd.demo.domain.user.repository.UserAccountRepository;
import cn.tigger.ddd.demo.domain.user.service.VerificationTokenVerifier;
import lombok.AllArgsConstructor;

/**
 * 换绑手机号命令处理器
 */
@AllArgsConstructor
public class RebindPhoneCommandHandler {

    private final UserAccountRepository userAccountRepository;
    private final VerificationTokenVerifier verificationTokenVerifier;

    public void handle(RebindPhoneCommand command) {
        verificationTokenVerifier.verify(command.getVerificationToken(), command.getNewPhone(), "REBIND_PHONE");
        UserAccount aggregate = userAccountRepository.findById(new UserId(command.getUserId()));
        if (aggregate == null) {
            throw new DomainException("USER_NOT_FOUND", "User not found");
        }
        aggregate.rebindPhone(Phone.of(command.getNewPhone()));
        userAccountRepository.save(aggregate);
    }
}
