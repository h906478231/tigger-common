package cn.tigger.ddd.demo.application.account;

import cn.tigger.ddd.demo.application.account.req.DisableAccountReq;
import cn.tigger.ddd.demo.application.account.req.EnableAccountReq;
import cn.tigger.ddd.demo.application.account.req.UnlockAccountReq;
import cn.tigger.ddd.demo.application.common.dto.CommandResultDTO;
import cn.tigger.ddd.demo.domain.account.api.DisableAccountCommandHandler;
import cn.tigger.ddd.demo.domain.account.api.EnableAccountCommandHandler;
import cn.tigger.ddd.demo.domain.account.api.UnlockAccountCommandHandler;
import cn.tigger.ddd.demo.domain.account.command.DisableAccountCommand;
import cn.tigger.ddd.demo.domain.account.command.EnableAccountCommand;
import cn.tigger.ddd.demo.domain.account.command.UnlockAccountCommand;
import cn.tigger.ddd.demo.domain.account.model.UserId;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AccountAdminApplicationService {

    private final DisableAccountCommandHandler disableAccountCommandHandler;
    private final EnableAccountCommandHandler enableAccountCommandHandler;
    private final UnlockAccountCommandHandler unlockAccountCommandHandler;

    public AccountAdminApplicationService(DisableAccountCommandHandler disableAccountCommandHandler,
                                          EnableAccountCommandHandler enableAccountCommandHandler,
                                          UnlockAccountCommandHandler unlockAccountCommandHandler) {
        this.disableAccountCommandHandler = disableAccountCommandHandler;
        this.enableAccountCommandHandler = enableAccountCommandHandler;
        this.unlockAccountCommandHandler = unlockAccountCommandHandler;
    }

    @Transactional(rollbackFor = Exception.class)
    public CommandResultDTO disableAccount(DisableAccountReq req) {
        disableAccountCommandHandler.handle(new DisableAccountCommand(
                new UserId(req.getTargetUserId()),
                req.getReason(),
                new UserId(req.getOperatorId())
        ));
        return CommandResultDTO.success();
    }

    @Transactional(rollbackFor = Exception.class)
    public CommandResultDTO enableAccount(EnableAccountReq req) {
        enableAccountCommandHandler.handle(new EnableAccountCommand(
                new UserId(req.getTargetUserId()),
                new UserId(req.getOperatorId())
        ));
        return CommandResultDTO.success();
    }

    @Transactional(rollbackFor = Exception.class)
    public CommandResultDTO unlockAccount(UnlockAccountReq req) {
        unlockAccountCommandHandler.handle(new UnlockAccountCommand(
                new UserId(req.getUserId()),
                new UserId(req.getOperatorId())
        ));
        return CommandResultDTO.success();
    }
}