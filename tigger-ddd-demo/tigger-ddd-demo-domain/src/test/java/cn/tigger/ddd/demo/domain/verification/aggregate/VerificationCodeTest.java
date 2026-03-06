package cn.tigger.ddd.demo.domain.verification.aggregate;

import cn.tigger.ddd.demo.domain.shared.DomainException;
import cn.tigger.ddd.demo.domain.verification.event.VerificationCodeExpiredEvent;
import cn.tigger.ddd.demo.domain.verification.event.VerificationCodeSentEvent;
import cn.tigger.ddd.demo.domain.verification.event.VerificationCodeVerifiedEvent;
import cn.tigger.ddd.demo.domain.verification.model.Channel;
import cn.tigger.ddd.demo.domain.verification.model.CodePurpose;
import cn.tigger.ddd.demo.domain.verification.model.CodeStatus;
import cn.tigger.ddd.demo.domain.verification.model.VerificationCodeId;
import cn.tigger.ddd.demo.domain.verification.model.VerificationToken;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * VerificationCode聚合根单元测试
 */
class VerificationCodeTest {

    private VerificationCode createPendingCode(String code, int expireSeconds) {
        return VerificationCode.create(
                new VerificationCodeId("code-001"),
                "13800138000",
                code,
                CodePurpose.REGISTER,
                Channel.SMS,
                expireSeconds
        );
    }

    @Test
    void create_成功后_应产生VerificationCodeSentEvent() {
        // Given & When
        VerificationCode verificationCode = createPendingCode("123456", 300);

        // Then: 聚合初始状态
        assertEquals("code-001", verificationCode.getId().getValue());
        assertEquals("13800138000", verificationCode.getTarget());
        assertEquals("123456", verificationCode.getCode());
        assertEquals(CodePurpose.REGISTER, verificationCode.getPurpose());
        assertEquals(Channel.SMS, verificationCode.getChannel());
        assertEquals(CodeStatus.PENDING, verificationCode.getStatus());
        assertNotNull(verificationCode.getCreatedAt());
        assertNotNull(verificationCode.getExpireAt());
        assertTrue(verificationCode.getExpireAt().isAfter(verificationCode.getCreatedAt()));

        // Then: 产生发送事件
        assertEquals(1, verificationCode.getDomainEvents().size());
        assertTrue(verificationCode.getDomainEvents().get(0) instanceof VerificationCodeSentEvent);
        VerificationCodeSentEvent event = (VerificationCodeSentEvent) verificationCode.getDomainEvents().get(0);
        assertEquals("code-001", event.getCodeId());
        assertEquals("13800138000", event.getTarget());
        assertEquals("REGISTER", event.getPurpose());
        assertEquals("SMS", event.getChannel());
    }

    @Test
    void verify_当验证码正确_应返回VerificationToken并产生VerificationCodeVerifiedEvent() {
        // Given
        VerificationCode verificationCode = createPendingCode("123456", 300);
        verificationCode.clearEvents();

        // When
        VerificationToken token = verificationCode.verify("123456");

        // Then: 状态与返回值正确
        assertNotNull(token);
        assertEquals("13800138000", token.getTarget());
        assertEquals(CodePurpose.REGISTER, token.getPurpose());
        assertEquals(CodeStatus.VERIFIED, verificationCode.getStatus());

        // Then: 产生校验通过事件
        assertEquals(1, verificationCode.getDomainEvents().size());
        assertTrue(verificationCode.getDomainEvents().get(0) instanceof VerificationCodeVerifiedEvent);
        VerificationCodeVerifiedEvent event = (VerificationCodeVerifiedEvent) verificationCode.getDomainEvents().get(0);
        assertEquals("code-001", event.getCodeId());
        assertEquals("13800138000", event.getTarget());
        assertEquals("REGISTER", event.getPurpose());
        assertEquals(token.getToken(), event.getVerificationToken());
    }

    @Test
    void verify_当验证码错误_应抛出CODE_MISMATCH且状态保持PENDING() {
        // Given
        VerificationCode verificationCode = createPendingCode("123456", 300);
        verificationCode.clearEvents();

        // When & Then
        DomainException exception = assertThrows(DomainException.class, () -> verificationCode.verify("000000"));
        assertEquals("CODE_MISMATCH", exception.getCode());

        // Then
        assertEquals(CodeStatus.PENDING, verificationCode.getStatus());
        assertEquals(0, verificationCode.getDomainEvents().size());
    }

    @Test
    void verify_当验证码已过期_应抛出CODE_EXPIRED并产生VerificationCodeExpiredEvent() {
        // Given
        VerificationCode verificationCode = createPendingCode("123456", -1);
        verificationCode.clearEvents();

        // When & Then
        DomainException exception = assertThrows(DomainException.class, () -> verificationCode.verify("123456"));
        assertEquals("CODE_EXPIRED", exception.getCode());

        // Then
        assertEquals(CodeStatus.EXPIRED, verificationCode.getStatus());
        assertEquals(1, verificationCode.getDomainEvents().size());
        assertTrue(verificationCode.getDomainEvents().get(0) instanceof VerificationCodeExpiredEvent);
    }

    @Test
    void verify_当状态非PENDING_应抛出CODE_NOT_PENDING() {
        // Given
        VerificationCode verificationCode = createPendingCode("123456", 300);
        verificationCode.clearEvents();
        verificationCode.verify("123456");
        verificationCode.clearEvents();

        // When & Then
        DomainException exception = assertThrows(DomainException.class, () -> verificationCode.verify("123456"));
        assertEquals("CODE_NOT_PENDING", exception.getCode());

        // Then
        assertEquals(CodeStatus.VERIFIED, verificationCode.getStatus());
        assertEquals(0, verificationCode.getDomainEvents().size());
    }

    @Test
    void markExpired_当状态为PENDING_应标记过期并产生事件() {
        // Given
        VerificationCode verificationCode = createPendingCode("123456", 300);
        verificationCode.clearEvents();

        // When
        verificationCode.markExpired();

        // Then
        assertEquals(CodeStatus.EXPIRED, verificationCode.getStatus());
        assertEquals(1, verificationCode.getDomainEvents().size());
        assertTrue(verificationCode.getDomainEvents().get(0) instanceof VerificationCodeExpiredEvent);
    }

    @Test
    void markExpired_当状态非PENDING_不应重复产生过期事件() {
        // Given
        VerificationCode verificationCode = createPendingCode("123456", 300);
        verificationCode.clearEvents();
        verificationCode.verify("123456");
        verificationCode.clearEvents();

        // When
        verificationCode.markExpired();

        // Then
        assertEquals(CodeStatus.VERIFIED, verificationCode.getStatus());
        assertEquals(0, verificationCode.getDomainEvents().size());
    }
}
