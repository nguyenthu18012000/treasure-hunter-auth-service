package com.TreasureHunter.AuthService.service.implement;

import com.TreasureHunter.AuthService.config.JwtUtils;
import com.TreasureHunter.AuthService.service.AuthService;
import com.TreasureHunter.CommonLib.dto.request.auth.LoginRequestDTO;
import com.TreasureHunter.CommonLib.dto.request.auth.RegisterRequestDTO;
import com.TreasureHunter.CommonLib.dto.response.auth.LoginResponseDTO;
import com.TreasureHunter.CommonLib.dto.response.user.UserResponseDTO;
import com.TreasureHunter.CommonLib.service.UserFeignClient;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {
    private final UserFeignClient userFeignClient;

    private final JwtUtils jwtUtils;

    public void register(RegisterRequestDTO request) {
        userFeignClient.register(request);
    }

    public LoginResponseDTO login(LoginRequestDTO request) {
        UserResponseDTO userResponse = userFeignClient.login(request);

        LoginResponseDTO response = new LoginResponseDTO();

        String token = jwtUtils.generateToken(
                String.valueOf(userResponse.getId()),
                Map.of("username", userResponse.getUsername(), "role", "")
        );

        response.setAccessToken(token);

        return response;
    }
}
