package com.tripmate;

import com.tripmate.common.exception.BusinessException;
import com.tripmate.common.exception.ErrorCode;
import com.tripmate.common.security.CurrentUser;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * 当前用户上下文验证：只有 SecurityContext 中存在 Long 型 principal 时才返回用户 ID，
 * 其余情况一律按未认证处理。
 */
class CurrentUserTest {

    private final CurrentUser currentUser = new CurrentUser();

    @AfterEach
    void clearContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void authenticated_shouldReturnUserId() {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(42L, null, List.of()));

        assertEquals(42L, currentUser.id());
    }

    @Test
    void noAuthentication_shouldThrow401() {
        SecurityContextHolder.clearContext();

        BusinessException e = assertThrows(BusinessException.class, currentUser::id);
        assertEquals(ErrorCode.UNAUTHORIZED.getCode(), e.getCode());
    }

    @Test
    void anonymousPrincipal_shouldThrow401() {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("anonymousUser", null, List.of()));

        BusinessException e = assertThrows(BusinessException.class, currentUser::id);
        assertEquals(ErrorCode.UNAUTHORIZED.getCode(), e.getCode());
    }
}
