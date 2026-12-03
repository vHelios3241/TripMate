package com.tripmate.user.service;

import com.tripmate.user.dto.RegisterRequest;
import com.tripmate.user.dto.RegisterResponse;

public interface UserService {

    // 注册
    RegisterResponse register(RegisterRequest request);
}