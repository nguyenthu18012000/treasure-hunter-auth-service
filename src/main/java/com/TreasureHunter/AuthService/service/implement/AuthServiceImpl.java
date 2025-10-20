package com.TreasureHunter.AuthService.service.implement;

import com.TreasureHunter.AuthService.config.JwtUtil;
import com.TreasureHunter.AuthService.service.AuthService;
import com.TreasureHunter.CommonLib.dto.request.auth.LoginRequestDTO;
import com.TreasureHunter.CommonLib.dto.request.auth.RegisterRequestDTO;
import com.TreasureHunter.CommonLib.dto.response.auth.LoginResponseDTO;
import com.TreasureHunter.CommonLib.dto.response.user.UserResponseDTO;
import com.TreasureHunter.CommonLib.service.UserFeignClient;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {
    private final UserFeignClient userFeignClient;

    private final JwtUtil jwtUtil;

    public void register(RegisterRequestDTO request) {
        userFeignClient.register(request);
    }

    public LoginResponseDTO login(LoginRequestDTO request) {
        UserResponseDTO userResponse = userFeignClient.login(request);

        LoginResponseDTO response = new LoginResponseDTO();

        response.setAccessToken(jwtUtil.generateLoginJwtToken(userResponse));

        return response;
    }
}
