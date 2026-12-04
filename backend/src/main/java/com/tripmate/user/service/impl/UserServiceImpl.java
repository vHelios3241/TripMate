package com.tripmate.user.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.tripmate.auth.JwtService;
import com.tripmate.common.exception.BusinessException;
import com.tripmate.common.exception.ErrorCode;
import com.tripmate.entity.User;
import com.tripmate.mapper.UserMapper;
import com.tripmate.user.dto.LoginRequest;
import com.tripmate.user.dto.LoginResponse;
import com.tripmate.user.dto.RegisterRequest;
import com.tripmate.user.dto.RegisterResponse;
import com.tripmate.user.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserMapper userMapper;
    private final BCryptPasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    /**
     * 用户注册
     * @param request 注册请求参数
     * @return 注册响应DTO
     */
    @Override
    @Transactional
    public RegisterResponse register(RegisterRequest request) {
        Long count = userMapper.selectCount(
                new QueryWrapper<User>().eq("username", request.getUsername())
        );
        if (count != null && count > 0) {
            throw new BusinessException(ErrorCode.USERNAME_ALREADY_EXISTS);
        }

        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setCreated_at(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));

        try {
            userMapper.insert(user);
        } catch (DuplicateKeyException e) {
            log.warn("Concurrent registration conflict for username: {}", request.getUsername());
            throw new BusinessException(ErrorCode.USERNAME_ALREADY_EXISTS);
        }

        return new RegisterResponse(user.getId(), user.getUsername(), user.getCreated_at());
    }

    /**
     * 用户登录
     * @param request 登录请求参数
     * @return 登录响应DTO
     */
    @Override
    public LoginResponse login(LoginRequest request) {
        User user = userMapper.selectOne(
                new QueryWrapper<User>().eq("username", request.getUsername())
        );

        if (user == null || !passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new BusinessException(ErrorCode.LOGIN_FAILED);
        }

        // 生成JWT令牌
        String token = jwtService.generateToken(user.getId());

        LoginResponse loginResponse = new LoginResponse(
                                token,
                                "Bearer",
                                // Token 过期时间（秒）
                                jwtService.getExpirationSeconds(),
                                user.getId(),
                                user.getUsername()
                        );
        return loginResponse;
    }
}