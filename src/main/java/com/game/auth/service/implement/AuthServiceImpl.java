package com.game.auth.service.implement;

import com.game.auth.config.JwtUtils;
import com.game.auth.service.AuthService;
import com.game.common.dto.request.auth.LoginRequestDTO;
import com.game.common.dto.request.auth.RegisterRequestDTO;
import com.game.common.dto.response.auth.LoginResponseDTO;
import com.game.common.dto.response.user.UserResponseDTO;
import com.game.common.response.BaseResponse;
import com.game.common.service.UserFeignClient;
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
