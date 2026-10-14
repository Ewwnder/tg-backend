package com.tg.avisaai.presentation.dto.auth;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "DTO para requisição de renovação de token")
public record AuthRefreshRequest(
    
    @Schema(description = "O token de atualização (Refresh Token) gerado no login", example = "dGhpcyBpcyBhIHNhbXBsZSByZWZyZXNoIHRva2Vu...")
    @NotBlank(message = "O refresh token não pode estar em branco")
    String refreshToken
) {}