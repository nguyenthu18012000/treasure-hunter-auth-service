package com.game.auth.controller;

import com.game.auth.service.AuthService;
import com.game.common.constant.CommonConstant;
import com.game.common.dto.request.auth.LoginRequestDTO;
import com.game.common.dto.request.auth.RegisterRequestDTO;
import com.game.common.dto.response.auth.LoginResponseDTO;
import com.game.common.response.BaseResponse;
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
            @Valid() @RequestBody() RegisterRequestDTO request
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
            @RequestBody() LoginRequestDTO request
    ) {
        System.out.println("Login request received: " + request.getUsername() + ", " + request.getPassword());
        LoginResponseDTO loginResponse = authService.login(request);
        BaseResponse<LoginResponseDTO> response = new BaseResponse<>(
                CommonConstant.RESPONSE_CODE.SUCCESS,
                CommonConstant.RESPONSE_MESSAGE.SUCCESS,
                loginResponse
        );
        return ResponseEntity.ok(response);
    }
}
