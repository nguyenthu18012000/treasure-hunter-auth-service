package com.TreasureHunter.AuthService.service.implement;

import com.TreasureHunter.AuthService.config.JwtUtils;
import com.TreasureHunter.AuthService.service.AuthService;
import com.TreasureHunter.CommonLib.dto.request.auth.LoginRequestDTO;
import com.TreasureHunter.CommonLib.dto.request.auth.RegisterRequestDTO;
import com.TreasureHunter.CommonLib.dto.response.auth.LoginResponseDTO;
import com.TreasureHunter.CommonLib.dto.response.user.UserResponseDTO;
import com.TreasureHunter.CommonLib.service.UserFeignClient;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.HashMap;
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
        Map<String, Object> claims = buildClaims(userResponse.getUsername(), "");
        return buildTokenPair(String.valueOf(userResponse.getId()), claims);
    }

    public LoginResponseDTO refreshToken(String refreshToken) {
        try {
            Claims claims = jwtUtils.validateAndGetClaims(refreshToken);
            if (!jwtUtils.isRefreshToken(claims)) {
                throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid token type");
            }

            String userId = claims.getSubject();
            String username = claims.get("username", String.class);
            String role = claims.get("role", String.class);

            Map<String, Object> newClaims = buildClaims(username, role);
            return buildTokenPair(userId, newClaims);
        } catch (JwtException | IllegalArgumentException ex) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid or expired refresh token");
        }
    }

    private Map<String, Object> buildClaims(String username, String role) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("username", username);
        claims.put("role", role == null ? "" : role);
        return claims;
    }

    private LoginResponseDTO buildTokenPair(String subject, Map<String, Object> claims) {
        LoginResponseDTO response = new LoginResponseDTO();
        response.setAccessToken(jwtUtils.generateAccessToken(subject, claims));
        response.setRefreshToken(jwtUtils.generateRefreshToken(subject, claims));
        return response;
    }
}
