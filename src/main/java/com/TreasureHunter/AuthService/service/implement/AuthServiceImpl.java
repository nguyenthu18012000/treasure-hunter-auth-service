package com.TreasureHunter.AuthService.service.implement;

import com.TreasureHunter.AuthService.service.AuthService;
import com.TreasureHunter.CommonLib.dto.request.auth.LoginRequestDTO;
import com.TreasureHunter.CommonLib.dto.request.auth.RegisterRequestDTO;
import com.TreasureHunter.CommonLib.dto.response.auth.LoginResponseDTO;
import com.TreasureHunter.CommonLib.service.UserFeignClient;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {
    private final UserFeignClient userFeignClient;

    public void register(RegisterRequestDTO request) {
        userFeignClient.register(request);
    }

    public LoginResponseDTO login(LoginRequestDTO request) {
        return userFeignClient.login(request);
    }
}
