package cn.tigger.ddd.demo.domain.verification.command;

import cn.tigger.ddd.demo.domain.shared.DomainException;
import cn.tigger.ddd.demo.domain.verification.aggregate.VerificationCode;
import cn.tigger.ddd.demo.domain.verification.event.VerificationCodeSentEvent;
import cn.tigger.ddd.demo.domain.verification.model.Channel;
import cn.tigger.ddd.demo.domain.verification.model.CodePurpose;
import cn.tigger.ddd.demo.domain.verification.model.CodeStatus;
import cn.tigger.ddd.demo.domain.verification.model.VerificationCodeId;
import cn.tigger.ddd.demo.domain.verification.repository.VerificationCodeRepository;
import cn.tigger.ddd.demo.domain.verification.service.VerificationCodeThrottlePolicy;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * SendVerificationCodeCommand命令处理器单元测试
 */
@ExtendWith(MockitoExtension.class)
class SendVerificationCodeCommandTest {

    @Mock
    private VerificationCodeRepository verificationCodeRepository;

    @Mock
    private VerificationCodeThrottlePolicy verificationCodeThrottlePolicy;

    @InjectMocks
    private SendVerificationCodeCommand.Handler handler;

    @Test
    void handle_发送成功_应调用限流检查并保存聚合() {
        // Given
        SendVerificationCodeCommand command = new SendVerificationCodeCommand(
                "13800138000",
                CodePurpose.REGISTER,
                Channel.SMS
        );

        // When
        VerificationCodeId result = handler.handle(command);

        // Then: 返回验证码ID
        assertNotNull(result);
        assertNotNull(result.getValue());

        // Then: 校验调用顺序（先限流检查，再保存）
        InOrder inOrder = inOrder(verificationCodeThrottlePolicy, verificationCodeRepository);
        inOrder.verify(verificationCodeThrottlePolicy).checkSendable("13800138000", CodePurpose.REGISTER);

        ArgumentCaptor<VerificationCode> captor = ArgumentCaptor.forClass(VerificationCode.class);
        inOrder.verify(verificationCodeRepository).save(captor.capture());

        // Then: 保存了正确的聚合
        VerificationCode saved = captor.getValue();
        assertNotNull(saved);
        assertEquals(result.getValue(), saved.getId().getValue());
        assertEquals("13800138000", saved.getTarget());
        assertEquals(CodePurpose.REGISTER, saved.getPurpose());
        assertEquals(Channel.SMS, saved.getChannel());
        assertEquals(CodeStatus.PENDING, saved.getStatus());
        assertNotNull(saved.getCreatedAt());
        assertNotNull(saved.getExpireAt());
        assertTrue(saved.getCode().matches("\\d{6}"));
        assertEquals(1, saved.getDomainEvents().size());
        assertTrue(saved.getDomainEvents().get(0) instanceof VerificationCodeSentEvent);

        VerificationCodeSentEvent event = (VerificationCodeSentEvent) saved.getDomainEvents().get(0);
        assertEquals(saved.getId().getValue(), event.getCodeId());
        assertEquals("13800138000", event.getTarget());
        assertEquals("REGISTER", event.getPurpose());
        assertEquals("SMS", event.getChannel());
    }

    @Test
    void handle_当触发限流_应抛出异常且不保存() {
        // Given
        SendVerificationCodeCommand command = new SendVerificationCodeCommand(
                "13800138000",
                CodePurpose.REGISTER,
                Channel.SMS
        );
        doThrow(new DomainException("SEND_TOO_FREQUENT", "发送过于频繁"))
                .when(verificationCodeThrottlePolicy)
                .checkSendable("13800138000", CodePurpose.REGISTER);

        // When & Then
        DomainException exception = assertThrows(DomainException.class, () -> handler.handle(command));
        assertEquals("SEND_TOO_FREQUENT", exception.getCode());

        verify(verificationCodeRepository, never()).save(any());
    }

    @Test
    void handle_连续发送_应返回有效ID并保存两次聚合() {
        // Given
        SendVerificationCodeCommand command = new SendVerificationCodeCommand(
                "13800138000",
                CodePurpose.REGISTER,
                Channel.SMS
        );

        // When
        VerificationCodeId first = handler.handle(command);
        VerificationCodeId second = handler.handle(command);

        // Then
        assertNotNull(first.getValue());
        assertNotNull(second.getValue());
        assertFalse(first.getValue().trim().isEmpty());
        assertFalse(second.getValue().trim().isEmpty());
        verify(verificationCodeThrottlePolicy, times(2)).checkSendable("13800138000", CodePurpose.REGISTER);
        verify(verificationCodeRepository, times(2)).save(any(VerificationCode.class));
    }
}
