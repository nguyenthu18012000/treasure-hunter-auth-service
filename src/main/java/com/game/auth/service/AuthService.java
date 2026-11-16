package com.game.auth.service;

import com.game.common.dto.request.auth.LoginRequestDTO;
import com.game.common.dto.request.auth.RegisterRequestDTO;
import com.game.common.dto.response.auth.LoginResponseDTO;

public interface AuthService {
    void register(RegisterRequestDTO request);

    LoginResponseDTO login(LoginRequestDTO request);
}
