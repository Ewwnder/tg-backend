package com.tg.avisaai.presentation.dto.categoria;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZonedDateTime;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema 
public record CategoriaListagemResponse(
    String id,
    String nome, 
    String descricao,
    Instant dataCadastro,
    Instant dataUltimaAtualizacao,
    boolean status
) {
    
}
