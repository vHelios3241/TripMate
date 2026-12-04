package com.tripmate.user.service;

import com.tripmate.user.dto.LoginRequest;
import com.tripmate.user.dto.LoginResponse;
import com.tripmate.user.dto.RegisterRequest;
import com.tripmate.user.dto.RegisterResponse;

public interface UserService {

    RegisterResponse register(RegisterRequest request);

    LoginResponse login(LoginRequest request);
}