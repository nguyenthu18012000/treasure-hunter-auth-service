package com.TreasureHunter.AuthService.service.implement;

import com.TreasureHunter.AuthService.config.JwtUtils;
import com.TreasureHunter.AuthService.service.AuthService;
import com.TreasureHunter.CommonLib.dto.request.auth.LoginRequestDTO;
import com.TreasureHunter.CommonLib.dto.request.auth.RegisterRequestDTO;
import com.TreasureHunter.CommonLib.dto.response.auth.LoginResponseDTO;
import com.TreasureHunter.CommonLib.dto.response.user.UserResponseDTO;
import com.TreasureHunter.CommonLib.response.BaseResponse;
import com.TreasureHunter.CommonLib.service.UserFeignClient;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserFeignClient userFeignClient;
    private final JwtUtils jwtUtils;

    @Override
    public void register(RegisterRequestDTO request) {
        userFeignClient.register(request);
    }

    @Override
    public LoginResponseDTO login(LoginRequestDTO request) {
        BaseResponse<UserResponseDTO> userResponse = userFeignClient.login(request);

        UserResponseDTO user = userResponse.getData();

        String token = jwtUtils.generateToken(
                String.valueOf(user.getId()),
                Map.of("username", user.getUsername(), "role", "")
        );

        LoginResponseDTO response = new LoginResponseDTO();
        response.setAccessToken(token);
        return response;
    }
}
