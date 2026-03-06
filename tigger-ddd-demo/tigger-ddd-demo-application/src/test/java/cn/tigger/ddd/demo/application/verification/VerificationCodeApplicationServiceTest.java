package cn.tigger.ddd.demo.application.verification;

import cn.tigger.ddd.demo.application.common.dto.CommandResultDTO;
import cn.tigger.ddd.demo.application.common.dto.VerificationTokenDTO;
import cn.tigger.ddd.demo.application.verification.req.SendVerificationCodeReq;
import cn.tigger.ddd.demo.application.verification.req.VerifyCodeReq;
import cn.tigger.ddd.demo.domain.shared.DomainException;
import cn.tigger.ddd.demo.domain.verification.command.SendVerificationCodeCommand;
import cn.tigger.ddd.demo.domain.verification.command.VerifyCodeCommand;
import cn.tigger.ddd.demo.domain.verification.model.Channel;
import cn.tigger.ddd.demo.domain.verification.model.CodePurpose;
import cn.tigger.ddd.demo.domain.verification.model.VerificationToken;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * VerificationCodeApplicationService应用层单元测试
 */
@ExtendWith(MockitoExtension.class)
class VerificationCodeApplicationServiceTest {

    @Mock
    private SendVerificationCodeCommand.Handler sendVerificationCodeCommandHandler;

    @Mock
    private VerifyCodeCommand.Handler verifyCodeCommandHandler;

    @InjectMocks
    private VerificationCodeApplicationService service;

    private void assertOnlyInteractedWith(Object expectedMock) {
        if (expectedMock != sendVerificationCodeCommandHandler) {
            verifyNoInteractions(sendVerificationCodeCommandHandler);
        }
        if (expectedMock != verifyCodeCommandHandler) {
            verifyNoInteractions(verifyCodeCommandHandler);
        }
        verifyNoMoreInteractions(expectedMock);
    }

    @Test
    void sendCode_成功后_应调用命令处理器并返回成功结果() {
        // Given
        SendVerificationCodeReq req = new SendVerificationCodeReq(
                "13800138000",
                CodePurpose.REGISTER,
                Channel.SMS
        );

        // When
        CommandResultDTO result = service.sendCode(req);

        // Then
        assertTrue(result.isSuccess());
        assertEquals("OK", result.getMessage());

        ArgumentCaptor<SendVerificationCodeCommand> captor = ArgumentCaptor.forClass(SendVerificationCodeCommand.class);
        verify(sendVerificationCodeCommandHandler).handle(captor.capture());

        SendVerificationCodeCommand command = captor.getValue();
        assertEquals("13800138000", command.getTarget());
        assertEquals(CodePurpose.REGISTER, command.getPurpose());
        assertEquals(Channel.SMS, command.getChannel());
        assertOnlyInteractedWith(sendVerificationCodeCommandHandler);
    }

    @Test
    void sendCode_当处理器抛出异常_应向上抛出() {
        // Given
        SendVerificationCodeReq req = new SendVerificationCodeReq(
                "13800138000",
                CodePurpose.REGISTER,
                Channel.SMS
        );
        when(sendVerificationCodeCommandHandler.handle(any(SendVerificationCodeCommand.class)))
                .thenThrow(new DomainException("SEND_TOO_FREQUENT", "发送过于频繁"));

        // When & Then
        DomainException exception = assertThrows(DomainException.class, () -> service.sendCode(req));
        assertEquals("SEND_TOO_FREQUENT", exception.getCode());
        verify(sendVerificationCodeCommandHandler).handle(any(SendVerificationCodeCommand.class));
        assertOnlyInteractedWith(sendVerificationCodeCommandHandler);
    }

    @Test
    void verifyCode_成功后_应调用命令处理器并返回DTO() {
        // Given
        VerifyCodeReq req = new VerifyCodeReq("13800138000", "123456", CodePurpose.REGISTER);
        VerificationToken token = new VerificationToken("13800138000", CodePurpose.REGISTER, 30);
        when(verifyCodeCommandHandler.handle(any(VerifyCodeCommand.class))).thenReturn(token);

        // When
        VerificationTokenDTO result = service.verifyCode(req);

        // Then
        assertEquals(token.getToken(), result.getToken());
        assertEquals(token.getTarget(), result.getTarget());
        assertEquals(token.getPurpose(), result.getPurpose());
        assertEquals(token.getExpireAt(), result.getExpireAt());

        ArgumentCaptor<VerifyCodeCommand> captor = ArgumentCaptor.forClass(VerifyCodeCommand.class);
        verify(verifyCodeCommandHandler).handle(captor.capture());
        VerifyCodeCommand command = captor.getValue();
        assertEquals("13800138000", command.getTarget());
        assertEquals("123456", command.getCode());
        assertEquals(CodePurpose.REGISTER, command.getPurpose());
        assertOnlyInteractedWith(verifyCodeCommandHandler);
    }

    @Test
    void verifyCode_当处理器抛出异常_应向上抛出() {
        // Given
        VerifyCodeReq req = new VerifyCodeReq("13800138000", "123456", CodePurpose.REGISTER);
        when(verifyCodeCommandHandler.handle(any(VerifyCodeCommand.class)))
                .thenThrow(new DomainException("CODE_MISMATCH", "验证码不正确"));

        // When & Then
        DomainException exception = assertThrows(DomainException.class, () -> service.verifyCode(req));
        assertEquals("CODE_MISMATCH", exception.getCode());
        verify(verifyCodeCommandHandler).handle(any(VerifyCodeCommand.class));
        assertOnlyInteractedWith(verifyCodeCommandHandler);
    }
}
