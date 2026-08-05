package com.BANK.bankapi.dto;

import com.BANK.bankapi.model.Gender;

public record AuthResponseDto(
      String message,
      Long userId,
      String fullName,
      String email,
      Gender gender,
      String token
    ) {}
