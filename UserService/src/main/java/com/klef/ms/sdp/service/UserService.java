package com.klef.ms.sdp.service;

import com.klef.ms.sdp.dto.LoginRequest;
import com.klef.ms.sdp.dto.RegisterRequest;
import com.klef.ms.sdp.dto.RegisterResponse;
import com.klef.ms.sdp.dto.UserResponse;

public interface UserService {

    RegisterResponse register(
            RegisterRequest request
    );

    UserResponse login(
            LoginRequest request
    );
}