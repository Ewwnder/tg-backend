package com.tg.avisaai.presentation.dto.categoria;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CategoriaCadastroRequest(
    @NotNull(message = "O nome da descrição não pode ser nulo")
    String nome,
    
    @Size(message = "O tamanho da descrição deve ser de no mínimo 3 caracteres", min=3)
    String descricao
) {

}
