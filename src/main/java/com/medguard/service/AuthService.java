package com.medguard.service;

import com.medguard.dto.request.LoginRequestDto;
import com.medguard.dto.request.RegisterRequestDto;
import com.medguard.dto.response.AuthResponseDto;

public interface AuthService {

    AuthResponseDto register(RegisterRequestDto registerRequestDto);
    AuthResponseDto login(LoginRequestDto loginRequestDto);
}