package com.tg.avisaai.presentation.dto.auth;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "DTO de resposta contendo os tokens JWT (accessToken e refreshToken) depois da autenticação com sucesso")
public record AuthLoginResponse(
@Schema(description = "Access Token JWT gerado após autenticação bem sucedida, deve ser utilizado nos headers das próximas requisições junto do texto 'Bearer'",
    example = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
)
String accessToken,

@Schema (description = "Refresh Token JWT gerado após autenticação bem sucedida, deve ser usada no endpoint /auth/refresh para conseguir outro um Access Token quando o atual expirar",
    example = "22fbeb74-51fa-41c3..."
)
String refreshToken
){}