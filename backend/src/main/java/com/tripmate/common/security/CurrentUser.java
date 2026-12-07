package com.tripmate.common.security;

import com.tripmate.common.exception.BusinessException;
import com.tripmate.common.exception.ErrorCode;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

/**
 * 当前登录用户上下文
 *
 * <p>业务层获取"当前操作者"的唯一入口。用户身份由 JwtAuthenticationFilter 解析令牌后
 * 写入 SecurityContext，principal 即用户 ID。业务代码不应直接访问 SecurityContextHolder，
 * 以免把认证细节散落到各处。</p>
 */
@Component
public class CurrentUser {

    /**
     * 获取当前登录用户 ID
     *
     * @return 用户 ID
     * @throws BusinessException 未携带有效身份信息时抛出 401
     */
    public Long id() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof Long userId)) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED);
        }
        return userId;
    }
}
