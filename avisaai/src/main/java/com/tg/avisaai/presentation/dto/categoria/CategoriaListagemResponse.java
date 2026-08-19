package com.tg.avisaai.presentation.dto.categoria;

import java.time.LocalDateTime;
import java.time.ZonedDateTime;

public record CategoriaListagemResponse(
    String id,
    String nome, 
    String descricao,
    ZonedDateTime dataCadastro,
    ZonedDateTime dataUltimaAtualizacao,
    boolean status
) {
    
}
