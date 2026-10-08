package com.tg.avisaai.presentation.dto.auth;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "DTO de resposta contendo o token JWT depois da autenticação com sucesso")
public record AuthResponse(
@Schema(description = "Token JWT gerado após autenticação bem sucedida, deve ser utilizado nos headers das próximas requisições junto do texto 'Bearer'",
    example = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
)
String accessToken,
String refreshToken
){}