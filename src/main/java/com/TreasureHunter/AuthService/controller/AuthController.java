package com.TreasureHunter.AuthService.controller;

import com.TreasureHunter.AuthService.dto.auth.RefreshTokenRequestDTO;
import com.TreasureHunter.AuthService.service.AuthService;
import com.TreasureHunter.CommonLib.constant.CommonConstant;
import com.TreasureHunter.CommonLib.dto.request.auth.LoginRequestDTO;
import com.TreasureHunter.CommonLib.dto.request.auth.RegisterRequestDTO;
import com.TreasureHunter.CommonLib.dto.response.auth.LoginResponseDTO;
import com.TreasureHunter.CommonLib.response.BaseResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<BaseResponse<Void>> register(
            @Valid @RequestBody RegisterRequestDTO request
    ) {
        authService.register(request);
        BaseResponse<Void> response = new BaseResponse<>(
                CommonConstant.RESPONSE_CODE.SUCCESS,
                CommonConstant.RESPONSE_MESSAGE.SUCCESS,
                null
        );
        return ResponseEntity.ok(response);
    }

    @PostMapping("/login")
    public ResponseEntity<BaseResponse<LoginResponseDTO>> login(
            @RequestBody LoginRequestDTO request
    ) {
        LoginResponseDTO loginResponse = authService.login(request);
        BaseResponse<LoginResponseDTO> response = new BaseResponse<>(
                CommonConstant.RESPONSE_CODE.SUCCESS,
                CommonConstant.RESPONSE_MESSAGE.SUCCESS,
                loginResponse
        );
        return ResponseEntity.ok(response);
    }

    @PostMapping("/refresh")
    public ResponseEntity<BaseResponse<LoginResponseDTO>> refresh(
            @Valid @RequestBody RefreshTokenRequestDTO request
    ) {
        LoginResponseDTO tokenPair = authService.refreshToken(request.getRefreshToken());
        BaseResponse<LoginResponseDTO> response = new BaseResponse<>(
                CommonConstant.RESPONSE_CODE.SUCCESS,
                CommonConstant.RESPONSE_MESSAGE.SUCCESS,
                tokenPair
        );
        return ResponseEntity.ok(response);
    }
}
