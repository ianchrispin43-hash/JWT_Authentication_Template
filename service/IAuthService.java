package com.BANK.bankapi.service;

import com.BANK.bankapi.dto.AuthResponseDto;
import com.BANK.bankapi.dto.LoginRequestDto;
import com.BANK.bankapi.dto.RegisterRequestDto;

import java.util.Map;

public interface IAuthService {
    
    AuthResponseDto register(RegisterRequestDto request);
    
    AuthResponseDto login(LoginRequestDto request);
    
    String refreshAccessToken(String refreshToken);
    
    String generateRefreshToken(String email);
    
    String extractEmailFromToken(String token);
    
    Map<String, Object> validateToken(String token);
}
