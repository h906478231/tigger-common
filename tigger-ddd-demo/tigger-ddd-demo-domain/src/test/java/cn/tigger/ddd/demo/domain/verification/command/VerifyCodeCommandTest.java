package cn.tigger.ddd.demo.domain.verification.command;

import cn.tigger.ddd.demo.domain.shared.DomainException;
import cn.tigger.ddd.demo.domain.verification.aggregate.VerificationCode;
import cn.tigger.ddd.demo.domain.verification.event.VerificationCodeExpiredEvent;
import cn.tigger.ddd.demo.domain.verification.event.VerificationCodeVerifiedEvent;
import cn.tigger.ddd.demo.domain.verification.model.Channel;
import cn.tigger.ddd.demo.domain.verification.model.CodePurpose;
import cn.tigger.ddd.demo.domain.verification.model.CodeStatus;
import cn.tigger.ddd.demo.domain.verification.model.VerificationCodeId;
import cn.tigger.ddd.demo.domain.verification.model.VerificationToken;
import cn.tigger.ddd.demo.domain.verification.repository.VerificationCodeRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * VerifyCodeCommand命令处理器单元测试
 */
@ExtendWith(MockitoExtension.class)
class VerifyCodeCommandTest {

    @Mock
    private VerificationCodeRepository verificationCodeRepository;

    @InjectMocks
    private VerifyCodeCommand.Handler handler;

    private VerificationCode createPendingCode(String code, int expireSeconds) {
        VerificationCode aggregate = VerificationCode.create(
                new VerificationCodeId("code-001"),
                "13800138000",
                code,
                CodePurpose.REGISTER,
                Channel.SMS,
                expireSeconds
        );
        aggregate.clearEvents();
        return aggregate;
    }

    @Test
    void handle_校验成功_应返回Token并保存聚合() {
        // Given
        VerificationCode aggregate = createPendingCode("123456", 300);
        when(verificationCodeRepository.findLatestByTargetAndPurpose("13800138000", CodePurpose.REGISTER))
                .thenReturn(Optional.of(aggregate));

        VerifyCodeCommand command = new VerifyCodeCommand("13800138000", "123456", CodePurpose.REGISTER);

        // When
        VerificationToken token = handler.handle(command);

        // Then
        assertNotNull(token);
        assertEquals("13800138000", token.getTarget());
        assertEquals(CodePurpose.REGISTER, token.getPurpose());
        assertEquals(CodeStatus.VERIFIED, aggregate.getStatus());

        assertEquals(1, aggregate.getDomainEvents().size());
        assertTrue(aggregate.getDomainEvents().get(0) instanceof VerificationCodeVerifiedEvent);
        VerificationCodeVerifiedEvent event = (VerificationCodeVerifiedEvent) aggregate.getDomainEvents().get(0);
        assertEquals("code-001", event.getCodeId());
        assertEquals("13800138000", event.getTarget());
        assertEquals("REGISTER", event.getPurpose());
        assertEquals(token.getToken(), event.getVerificationToken());

        verify(verificationCodeRepository).save(aggregate);
    }

    @Test
    void handle_当验证码不存在_应抛出CODE_NOT_FOUND且不保存() {
        // Given
        when(verificationCodeRepository.findLatestByTargetAndPurpose("13800138000", CodePurpose.REGISTER))
                .thenReturn(Optional.empty());

        VerifyCodeCommand command = new VerifyCodeCommand("13800138000", "123456", CodePurpose.REGISTER);

        // When & Then
        DomainException exception = assertThrows(DomainException.class, () -> handler.handle(command));
        assertEquals("CODE_NOT_FOUND", exception.getCode());

        verify(verificationCodeRepository, never()).save(any());
    }

    @Test
    void handle_当验证码不匹配_应抛出CODE_MISMATCH且不保存() {
        // Given
        VerificationCode aggregate = createPendingCode("123456", 300);
        when(verificationCodeRepository.findLatestByTargetAndPurpose("13800138000", CodePurpose.REGISTER))
                .thenReturn(Optional.of(aggregate));

        VerifyCodeCommand command = new VerifyCodeCommand("13800138000", "000000", CodePurpose.REGISTER);

        // When & Then
        DomainException exception = assertThrows(DomainException.class, () -> handler.handle(command));
        assertEquals("CODE_MISMATCH", exception.getCode());
        assertEquals(CodeStatus.PENDING, aggregate.getStatus());
        assertEquals(0, aggregate.getDomainEvents().size());

        verify(verificationCodeRepository, never()).save(any());
    }

    @Test
    void handle_当验证码已过期_应抛出CODE_EXPIRED且不保存() {
        // Given
        VerificationCode aggregate = createPendingCode("123456", -1);
        when(verificationCodeRepository.findLatestByTargetAndPurpose("13800138000", CodePurpose.REGISTER))
                .thenReturn(Optional.of(aggregate));

        VerifyCodeCommand command = new VerifyCodeCommand("13800138000", "123456", CodePurpose.REGISTER);

        // When & Then
        DomainException exception = assertThrows(DomainException.class, () -> handler.handle(command));
        assertEquals("CODE_EXPIRED", exception.getCode());
        assertEquals(CodeStatus.EXPIRED, aggregate.getStatus());
        assertEquals(1, aggregate.getDomainEvents().size());
        assertTrue(aggregate.getDomainEvents().get(0) instanceof VerificationCodeExpiredEvent);
        VerificationCodeExpiredEvent event = (VerificationCodeExpiredEvent) aggregate.getDomainEvents().get(0);
        assertEquals("code-001", event.getCodeId());

        verify(verificationCodeRepository, never()).save(any());
    }
}
