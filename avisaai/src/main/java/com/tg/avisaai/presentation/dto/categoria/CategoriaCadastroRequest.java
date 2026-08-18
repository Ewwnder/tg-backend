package com.tg.avisaai.presentation.dto.categoria;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CategoriaCadastroRequest(
    @NotNull
    String nome,
    
    @Size(min=3)
    String descricao
) {

}
